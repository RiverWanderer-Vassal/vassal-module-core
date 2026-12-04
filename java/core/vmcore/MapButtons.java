package vmcore;

import VASSAL.build.AbstractConfigurable;
import VASSAL.build.Buildable;
import VASSAL.build.GameModule;
import VASSAL.build.module.Chatter;
import VASSAL.build.module.Map;
import VASSAL.build.module.documentation.HelpFile;
import VASSAL.build.module.map.Drawable;
import VASSAL.build.module.map.ImageSaver;
import VASSAL.build.module.map.Zoomer;
import VASSAL.command.Command;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/**
 * CORE FILE (from vassal-module-core, kept up to date by tools/sync-core.sh: change it in core, not here).
 *
 * The CCN UE standard map features for any Vassal map, added as a child of the Map in buildFile.xml (no Map subclass;
 * vmod.map_buttons() in build.py writes it):
 * <ul>
 * <li>a column of buttons painted down the map's right edge, as CCN UE's (cc-ue-core BoardButtons): zoom in, zoom out,
 *     the whole map, a picture of the map (Vassal's Save Image), a comment for the log, and help. A pointer resting on
 *     one names it. Which buttons, and in what order: the {@code buttons} attribute;</li>
 * <li>the mouse wheel or a two-finger scroll moves the map (Shift, or a sideways swipe: across); Ctrl or Cmd + wheel,
 *     or a trackpad pinch, zooms smoothly about the pointer. Vassal's own wheel zoom (in steps, about the window's
 *     centre) is taken off the map;</li>
 * <li>the map redraws in full when it scrolls (Swing's quick scroll would copy the buttons along with the map);</li>
 * <li>the toolbar's zoom buttons are hidden (the map's own do their work), unless {@code toolbarZoom} is true.</li>
 * </ul>
 * A game can change what a button does ({@link #setAction}, e.g. its own welcome window for help), add the game's
 * moment to a comment ({@link #commentContext}) and translate the hover names ({@link #translate}).
 */
public class MapButtons extends AbstractConfigurable implements Drawable {
  /** The button names for the {@code buttons} attribute, in their default order. */
  public static final String ZOOM_IN = "zoomIn", ZOOM_OUT = "zoomOut", FIT = "fit", SAVE = "save", COMMENT = "comment",
                             HELP = "help";
  public static final String DEFAULT_BUTTONS = String.join(",", ZOOM_IN, ZOOM_OUT, FIT, SAVE, COMMENT, HELP);
  static final String[][] NAMES = {
    {ZOOM_IN, "Zoom in"}, {ZOOM_OUT, "Zoom out"}, {FIT, "The whole map"}, {SAVE, "Save a picture of the map"},
    {COMMENT, "Comment for the log"}, {HELP, "Help"},
  };

  /** Hover names in the player's language: called with "mapButtons.&lt;button&gt;"; null keeps the English. */
  public static Function<String, String> translate = k -> null;
  /** The game's moment for a comment line ("Turn 3, French impulse"); by default the properties in commentContext. */
  public static Supplier<String> commentContext = null;

  static final Color FACE = new Color(255, 250, 235, 215), EDGE = new Color(0x8c7a52), INK = new Color(0x2a1d0a),
                     HOVER = new Color(0xb0402a);
  static final int SIZE = 30, STEP = 36, MARGIN = 10;
  /** The wheel zoom's range and step, and the wheel's pan step (as CCN UE's BoardCanvas). */
  public static final double MIN_ZOOM = 0.2, MAX_ZOOM = 1.6, WHEEL_ZOOM = 1.12, BUTTON_ZOOM = 1.25, PAN_STEP = 36;

  private Map map;
  private final List<String> shown = new ArrayList<>();
  private final java.util.Map<String, Runnable> actions = new java.util.HashMap<>();
  private String help = "How to use this module";
  private String context = "";
  private boolean toolbarZoom = false;
  private int hover = -1;
  private boolean pressed;
  private boolean settled;

  public MapButtons() { setButtons(DEFAULT_BUTTONS); }

  // ---------------------------------------------------------------- attributes (buildFile.xml)

  @Override public String[] getAttributeNames() { return new String[] {"buttons", "help", "commentContext", "toolbarZoom"}; }
  @Override public String[] getAttributeDescriptions() {
    return new String[] {"Buttons, in order (" + DEFAULT_BUTTONS + ")", "Help button opens (a Help menu item's title)",
                         "Properties named in a comment (e.g. Turn,Phase)", "Keep the toolbar's zoom buttons"};
  }
  @Override public Class<?>[] getAttributeTypes() { return new Class<?>[] {String.class, String.class, String.class, Boolean.class}; }

  @Override
  public void setAttribute(String key, Object value) {
    final String v = value == null ? "" : value.toString();
    switch (key) {
    case "buttons": setButtons(v); break;
    case "help": help = v; break;
    case "commentContext": context = v; break;
    case "toolbarZoom": toolbarZoom = Boolean.parseBoolean(v); break;
    default: break;
    }
  }

  @Override
  public String getAttributeValueString(String key) {
    switch (key) {
    case "buttons": return String.join(",", shown);
    case "help": return help;
    case "commentContext": return context;
    case "toolbarZoom": return String.valueOf(toolbarZoom);
    default: return null;
    }
  }

  private void setButtons(String list) {
    shown.clear();
    for (String s : list.split(",")) {
      final String b = s.trim();
      for (String[] n : NAMES) if (n[0].equals(b) && !shown.contains(b)) shown.add(b);
    }
  }

  @Override public Class<?>[] getAllowableConfigureComponents() { return new Class<?>[0]; }
  @Override public HelpFile getHelpFile() { return null; }
  public static String getConfigureTypeName() { return "Map buttons (CCN UE standard)"; }

  // ---------------------------------------------------------------- on the map

  @Override
  public void addTo(Buildable parent) {
    map = (Map) parent;
    map.addDrawComponent(this);
    map.addLocalMouseListenerFirst(clicks);
    map.getView().addMouseMotionListener(moves);
    map.getView().addMouseWheelListener(wheel);
  }

  @Override
  public void removeFrom(Buildable parent) {
    map.removeDrawComponent(this);
    map.removeLocalMouseListener(clicks);
    map.getView().removeMouseMotionListener(moves);
    map.getView().removeMouseWheelListener(wheel);
  }

  /** The map these buttons are on (null before the module is built). */
  public Map getMap() { return map; }

  /** The buttons shown, in order. */
  public List<String> buttons() { return new ArrayList<>(shown); }

  /** Replaces what a button does (e.g. help opening the game's own welcome window); null restores the standard. */
  public void setAction(String button, Runnable action) {
    if (action == null) actions.remove(button); else actions.put(button, action);
  }

  /** The MapButtons on a map, or null. */
  public static MapButtons on(Map m) {
    final List<MapButtons> l = m.getComponentsOf(MapButtons.class);
    return l.isEmpty() ? null : l.get(0);
  }

  /** The hover name of a button, in the player's language when the game translates it. */
  public static String tip(String button) {
    final String t = translate.apply("mapButtons." + button);
    if (t != null) return t;
    for (String[] n : NAMES) if (n[0].equals(button)) return n[1];
    return button;
  }

  /** The part of the map's window in view, in the view's coordinates. */
  private Rectangle visible() { return map.getView().getVisibleRect(); }

  /** Button i's place, in the view's coordinates (down the right edge of what is in view). */
  public Rectangle at(int i) {
    final Rectangle v = visible();
    return new Rectangle(v.x + v.width - SIZE - MARGIN, v.y + MARGIN + i * STEP, SIZE, SIZE);
  }

  /** The button at a point of the view, or null. */
  public String hit(Point c) {
    for (int i = 0; i < shown.size(); i++) if (at(i).contains(c)) return shown.get(i);
    return null;
  }

  /** Does what the button does. False for a button not shown. */
  public boolean press(String button) {
    if (!shown.contains(button)) return false;
    final Runnable r = actions.get(button);
    if (r != null) { r.run(); return true; }
    switch (button) {
    case ZOOM_IN: zoomStep(BUTTON_ZOOM); break;
    case ZOOM_OUT: zoomStep(1 / BUTTON_ZOOM); break;
    case FIT: zoomFit(); break;
    case SAVE: for (ImageSaver s : map.getComponentsOf(ImageSaver.class)) { s.writeMapAsImage(); break; } break;
    case COMMENT: askComment(); break;
    case HELP: openHelp(); break;
    default: break;
    }
    return true;
  }

  private final MouseListener clicks = new MouseListener() {
    // local mouse listener, first in line: a press on a button is consumed, so pieces under it are not picked up
    private boolean on(MouseEvent e) {
      return SwingUtilities.isLeftMouseButton(e) && hit(map.mapToComponent(e.getPoint())) != null;
    }
    @Override public void mousePressed(MouseEvent e) {
      if (!on(e)) return;
      pressed = true;
      e.consume();
      press(hit(map.mapToComponent(e.getPoint())));
    }
    @Override public void mouseReleased(MouseEvent e) { if (pressed) { pressed = false; e.consume(); } }
    @Override public void mouseClicked(MouseEvent e) { if (on(e)) e.consume(); }
    @Override public void mouseEntered(MouseEvent e) { }
    @Override public void mouseExited(MouseEvent e) { hover(null); }
  };

  private final MouseMotionAdapter moves = new MouseMotionAdapter() {
    @Override public void mouseMoved(MouseEvent e) { hover(e.getPoint()); }
  };

  private void hover(Point c) {
    int h = -1;
    if (c != null) {
      final String b = hit(c);
      h = b == null ? -1 : shown.indexOf(b);
    }
    if (h != hover) { hover = h; map.getView().repaint(); }
  }

  // ---------------------------------------------------------------- the wheel and zoom

  private final MouseWheelListener wheel = this::wheel;

  /** Plain wheel or two-finger scroll: the map moves (Shift: across). Ctrl or Cmd + wheel, or a pinch: zoom about the pointer. */
  public void wheel(MouseWheelEvent e) {
    settle();
    e.consume();
    final double rot = e.getPreciseWheelRotation();
    if (rot == 0) return;
    if (e.isControlDown() || e.isMetaDown()) { zoomTo(map.getZoom() * Math.pow(WHEEL_ZOOM, -rot), e.getPoint()); return; }
    final JViewport vp = viewport();
    if (vp == null) return;
    final Point p = vp.getViewPosition();
    final Dimension ext = vp.getExtentSize();
    final int maxX = Math.max(0, map.getView().getWidth() - ext.width), maxY = Math.max(0, map.getView().getHeight() - ext.height);
    final double d = rot * PAN_STEP;
    if (e.isShiftDown()) p.x = (int) Math.round(Math.max(0, Math.min(maxX, p.x + d)));
    else p.y = (int) Math.round(Math.max(0, Math.min(maxY, p.y + d)));
    vp.setViewPosition(p);
  }

  private JViewport viewport() { return (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, map.getView()); }

  /** Zooms to the factor (kept in range), the map point under the view point mouse staying under it. */
  public void zoomTo(double target, Point mouse) {
    final List<Zoomer> zs = map.getComponentsOf(Zoomer.class);
    if (zs.isEmpty()) return;
    final double z0 = map.getZoom(), z = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, target));
    if (Math.abs(z - z0) < 1e-6) return;
    final Point at = map.componentToMap(mouse);
    final JViewport vp = viewport();
    final Point onScreen = vp == null ? new Point(0, 0) : SwingUtilities.convertPoint(map.getView(), mouse, vp);
    zs.get(0).setZoomFactor(z);
    map.getView().revalidate();
    if (vp == null) return;
    vp.getParent().validate();
    final Point now = map.mapToComponent(at);
    final int maxX = Math.max(0, map.getView().getWidth() - vp.getExtentSize().width);
    final int maxY = Math.max(0, map.getView().getHeight() - vp.getExtentSize().height);
    vp.setViewPosition(new Point(Math.max(0, Math.min(maxX, now.x - onScreen.x)), Math.max(0, Math.min(maxY, now.y - onScreen.y))));
  }

  /** Zoom in (factor above 1) or out about the middle of the view. */
  public void zoomStep(double factor) {
    final Rectangle r = visible();
    zoomTo(map.getZoom() * factor, new Point(r.x + r.width / 2, r.y + r.height / 2));
  }

  /** The whole map in the window. */
  public void zoomFit() {
    final JViewport vp = viewport();
    final double z0 = map.getZoom();
    final double w = map.getView().getWidth() / z0, h = map.getView().getHeight() / z0;
    if (vp == null || w <= 0 || h <= 0) return;
    final Dimension ext = vp.getExtentSize();
    if (ext.width <= 0 || ext.height <= 0) return;
    final Rectangle r = visible();
    zoomTo(Math.min(ext.width / w, ext.height / h), new Point(r.x + r.width / 2, r.y + r.height / 2));
  }

  /**
   * Once the map is in its window: only this wheel on the map (Vassal's Zoomer adds its own, which zooms in steps and
   * scrolls as well), the map redrawn in full when it scrolls, and the toolbar's zoom buttons hidden.
   */
  private void settle() {
    if (settled || map == null) return;
    for (MouseWheelListener l : map.getView().getMouseWheelListeners()) {
      if (l != wheel) map.getView().removeMouseWheelListener(l);
    }
    final JViewport vp = viewport();
    if (vp == null) return;
    vp.setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
    if (!toolbarZoom) {
      for (Zoomer z : map.getComponentsOf(Zoomer.class)) {
        for (String f : new String[] {"zoomInButton", "zoomOutButton", "zoomPickButton"}) {
          try {
            final java.lang.reflect.Field fl = Zoomer.class.getDeclaredField(f);
            fl.setAccessible(true);
            final Object b = fl.get(z);
            if (b instanceof java.awt.Component) ((java.awt.Component) b).setVisible(false);
          }
          catch (ReflectiveOperationException | RuntimeException ignored) { /* an older or newer Zoomer: leave it */ }
        }
      }
    }
    settled = true;
  }

  // ---------------------------------------------------------------- comment and help

  /** Asks for a comment and puts it in the log as the player's own "#comment" line. */
  private void askComment() {
    final String text = javax.swing.JOptionPane.showInputDialog(GameModule.getGameModule().getPlayerWindow(),
        tip(COMMENT) + ":", tip(COMMENT), javax.swing.JOptionPane.PLAIN_MESSAGE);
    if (text != null) comment(text);
  }

  /** The "#comment" line for this text (who and, where the game gives it, when); null for no text. */
  public String commentLine(String text) {
    if (text == null || text.trim().isEmpty()) return null;
    final GameModule gm = GameModule.getGameModule();
    final Object name = gm.getPrefs().getValue(GameModule.REAL_NAME);
    String when = commentContext != null ? commentContext.get() : "";
    if (commentContext == null) {
      final List<String> parts = new ArrayList<>();
      for (String p : context.split(",")) {
        if (p.trim().isEmpty()) continue;
        final Object v = gm.getProperty(p.trim());
        if (v != null && !v.toString().isEmpty()) parts.add(p.trim() + " " + v);
      }
      when = String.join(", ", parts);
    }
    final String who = name == null || name.toString().isEmpty() ? "" : name.toString();
    final String head = who.isEmpty() && (when == null || when.isEmpty()) ? "" :
      " (" + who + (who.isEmpty() || when == null || when.isEmpty() ? "" : ", ") + (when == null ? "" : when) + ")";
    return "#comment" + head + ": " + text.trim();
  }

  /** Puts the comment in the log (the chat, sent to the other players). Returns the command, or null for no text. */
  public Command comment(String text) {
    final String line = commentLine(text);
    if (line == null) return null;
    final Command c = new Chatter.DisplayText(GameModule.getGameModule().getChatter(), line);
    c.execute();
    GameModule.getGameModule().sendAndLog(c);
    return c;
  }

  /** Opens the Help menu item named by the help attribute (the first Help page if there is no such item). */
  private void openHelp() {
    final List<VASSAL.build.Configurable> docs = new ArrayList<>();
    for (VASSAL.build.module.Documentation d : GameModule.getGameModule().getComponentsOf(VASSAL.build.module.Documentation.class)) {
      for (Buildable b : d.getBuildables()) if (b instanceof VASSAL.build.Configurable) docs.add((VASSAL.build.Configurable) b);
    }
    VASSAL.build.Configurable pick = null;
    for (VASSAL.build.Configurable d : docs) if (help.equals(d.getConfigureName())) { pick = d; break; }
    if (pick == null) for (VASSAL.build.Configurable d : docs) {
      if (d instanceof VASSAL.build.module.documentation.BrowserHelpFile) { pick = d; break; }
    }
    if (pick == null) return;
    try { pick.getClass().getMethod("launch").invoke(pick); }
    catch (ReflectiveOperationException e) {
      GameModule.getGameModule().warn("Help could not be opened: " + help);
    }
  }

  // ---------------------------------------------------------------- drawing

  @Override public boolean drawAboveCounters() { return true; }

  @Override
  public void draw(Graphics g0, Map m) {
    if (Boolean.getBoolean("vmcore.film")) return;   // not in a film of the game
    settle();
    final Graphics2D g = (Graphics2D) g0.create();
    try {
      final double os = g.getDeviceConfiguration().getDefaultTransform().getScaleX();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      final AffineTransform t = g.getTransform();   // drawn in view pixels: the drawing's scale undone
      t.scale(os, os);
      g.setTransform(t);
      for (int i = 0; i < shown.size(); i++) {
        final Rectangle r = at(i);
        g.setColor(FACE); g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g.setColor(i == hover ? HOVER : EDGE);
        g.setStroke(new BasicStroke(i == hover ? 2.2f : 1.5f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        icon(g, shown.get(i), r);
      }
      if (hover >= 0 && hover < shown.size()) tipBox(g, at(hover), tip(shown.get(hover)));
    }
    finally { g.dispose(); }
  }

  private static void icon(Graphics2D g, String b, Rectangle r) {
    g.setColor(INK);
    switch (b) {
    case ZOOM_IN: case ZOOM_OUT: case FIT: case HELP: {
      final String s = ZOOM_IN.equals(b) ? "+" : ZOOM_OUT.equals(b) ? "−" : FIT.equals(b) ? "⤢" : "?";
      g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, FIT.equals(b) ? 16 : 20));
      final FontMetrics fm = g.getFontMetrics();
      g.drawString(s, r.x + (r.width - fm.stringWidth(s)) / 2, r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2);
      break;
    }
    case SAVE: {   // a camera
      g.setStroke(new BasicStroke(1.6f));
      g.drawRoundRect(r.x + 6, r.y + 10, 18, 12, 3, 3);
      g.drawRect(r.x + 11, r.y + 7, 7, 3);
      g.drawOval(r.x + 11, r.y + 12, 8, 8);
      break;
    }
    case COMMENT: {   // a speech bubble with lines of writing
      g.setStroke(new BasicStroke(1.6f));
      final int x = r.x + 6, y = r.y + 7, w = 18, h = 12;
      g.drawRoundRect(x, y, w, h, 5, 5);
      g.drawLine(x + 4, y + h, x + 3, y + h + 5);
      g.drawLine(x + 3, y + h + 5, x + 9, y + h);
      g.setStroke(new BasicStroke(1.2f));
      g.drawLine(x + 4, y + 4, x + w - 4, y + 4);
      g.drawLine(x + 4, y + 8, x + w - 7, y + 8);
      break;
    }
    default: break;
    }
  }

  /** The button's name, to its left; wrapped, never cut, if it is long. */
  private void tipBox(Graphics2D g, Rectangle r, String text) {
    g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
    final FontMetrics fm = g.getFontMetrics();
    final int maxW = Math.max(120, visible().width / 3);
    final List<String> lines = new ArrayList<>();
    String line = "";
    for (String word : text.split(" ")) {
      final String next = line.isEmpty() ? word : line + " " + word;
      if (!line.isEmpty() && fm.stringWidth(next) > maxW) { lines.add(line); line = word; } else line = next;
    }
    lines.add(line);
    int w = 0;
    for (String l : lines) w = Math.max(w, fm.stringWidth(l));
    w += 14;
    final int h = lines.size() * fm.getHeight() + 8;
    final int x = r.x - w - 6, y = r.y + (r.height - h) / 2;
    g.setColor(new Color(250, 246, 232, 240)); g.fillRoundRect(x, y, w, h, 8, 8);
    g.setColor(EDGE); g.setStroke(new BasicStroke(1f)); g.drawRoundRect(x, y, w, h, 8, 8);
    g.setColor(INK);
    for (int i = 0; i < lines.size(); i++) g.drawString(lines.get(i), x + 7, y + 4 + fm.getAscent() + i * fm.getHeight());
  }
}
