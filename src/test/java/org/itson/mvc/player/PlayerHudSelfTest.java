package org.itson.mvc.player;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.Side;
import org.itson.game.PlayerProfile;
import org.itson.mvc.tile.TileView;

/**
 * Pruebas headless (sin JUnit) de la arquitectura MVC de la mano
 * (HandModel/HandView/HandController/HandComponent) y de la tarjeta de jugador
 * (PlayerInfoModel/PlayerInfoPanel/PlayerInfoController/PlayerInfoComponent).
 */
public class PlayerHudSelfTest {

    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        try {
            SwingUtilities.invokeAndWait(PlayerHudSelfTest::runAll);
        } catch (Throwable t) {
            Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null) ? t.getCause() : t;
            cause.printStackTrace();
            System.out.println("FALLO: excepcion no controlada: " + cause);
            System.exit(1);
        }
        if (!failures.isEmpty()) {
            for (String failure : failures) {
                System.out.println("FALLO: " + failure);
            }
            System.out.println("FALLIDAS: " + failures.size() + " de " + (passed + failures.size()));
            System.exit(1);
        }
        System.out.println("OK: " + passed + " pruebas");
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
        } else {
            failures.add(description);
        }
    }

    private static Tile tile(int id, int a, int b) {
        return new Tile(id, new FaceTile(Side.LEFT, a), new FaceTile(Side.RIGHT, b), false);
    }

    private static void runAll() {
        testHandModel();
        testHandViewAndController();
        testHandComponent();
        testHandComponentManyTiles();
        testPlayerInfoModel();
        testPlayerInfoControllerAndView();
        testPlayerInfoComponent();
    }

    // ------------------------------------------------------------------ MANO

    private static void testHandModel() {
        Tile t1 = tile(1, 3, 5);
        Tile t2 = tile(2, 6, 6);
        Tile t3 = tile(3, 0, 4);

        HandModel model = new HandModel();
        check(model.getPlayerName().isEmpty(), "HandModel inicia con playerName vacio");
        check(model.getAvatarPath() == null, "HandModel inicia con avatarPath null");
        check(model.getTiles().isEmpty(), "HandModel inicia sin fichas");
        check(model.getSelectedTile() == null, "HandModel inicia sin seleccion");
        check(model.isInputEnabled(), "HandModel inicia con inputEnabled=true");
        check(!model.isTurnIndicator(), "HandModel inicia con turnIndicator=false");

        model.setPlayerName("El_Gallo");
        check("El_Gallo".equals(model.getPlayerName()), "HandModel.setPlayerName/getPlayerName");
        model.setPlayerName(null);
        check(model.getPlayerName().isEmpty(), "HandModel.setPlayerName(null) normaliza a vacio");
        model.setAvatarPath("/avatars/El_Gallo.jpg");
        check("/avatars/El_Gallo.jpg".equals(model.getAvatarPath()), "HandModel.setAvatarPath/getAvatarPath");

        model.setTiles(Arrays.asList(t1, t2, t3));
        List<Tile> tiles = model.getTiles();
        check(tiles.size() == 3 && tiles.get(0) == t1 && tiles.get(1) == t2 && tiles.get(2) == t3,
                "HandModel.setTiles guarda las fichas en orden");
        boolean unmodifiable = false;
        try {
            tiles.add(t1);
        } catch (UnsupportedOperationException ex) {
            unmodifiable = true;
        }
        check(unmodifiable, "HandModel.getTiles devuelve copia no modificable");

        model.setSelectedTile(t2);
        check(model.getSelectedTile() == t2, "HandModel.setSelectedTile/getSelectedTile");
        model.setTiles(Arrays.asList(t3));
        check(model.getSelectedTile() == null, "HandModel.setTiles limpia la seleccion");
        model.setTiles(null);
        check(model.getTiles().isEmpty(), "HandModel.setTiles(null) deja la mano vacia");
        model.setTiles(Arrays.asList(t1, null, t2));
        check(model.getTiles().size() == 2, "HandModel.setTiles ignora elementos null");

        model.setInputEnabled(false);
        check(!model.isInputEnabled(), "HandModel.setInputEnabled(false)");
        model.setInputEnabled(true);
        check(model.isInputEnabled(), "HandModel.setInputEnabled(true)");
        model.setTurnIndicator(true);
        check(model.isTurnIndicator(), "HandModel.setTurnIndicator(true)");
        model.setTurnIndicator(false);
        check(!model.isTurnIndicator(), "HandModel.setTurnIndicator(false)");
    }

    private static void testHandViewAndController() {
        Tile t1 = tile(1, 3, 5);
        Tile t2 = tile(2, 6, 6);
        Tile t3 = tile(3, 0, 4);

        HandModel model = new HandModel();
        model.setPlayerName("El_Gallo");
        model.setAvatarPath("/avatars/El_Gallo.jpg");
        model.setTurnIndicator(true);
        HandView view = new HandView(model);

        check(view.getModel() == model, "HandView.getModel devuelve el modelo recibido");
        boolean prefOk = view.getPreferredSize().width == 1000
                && view.getPreferredSize().height >= 140
                && view.getPreferredSize().height <= 190;
        check(prefOk, "HandView tamano preferido ~1000x150 (fue "
                + view.getPreferredSize().width + "x" + view.getPreferredSize().height + ")");
        check(!view.isOpaque(), "HandView debe ser no opaco para pintar fondo redondeado");
        check(hasLabelWithText(view, "Turno de El_Gallo"),
                "HandView.refresh muestra 'Turno de X' con turnIndicator=true");
        check(hasLabelWithText(view, "EN TURNO"), "HandView.refresh muestra indicador EN TURNO");

        boolean headerOk = true;
        try {
            model.setTurnIndicator(false);
            model.setPlayerName("La_dama");
            view.refresh();
            model.setAvatarPath("/avatars/no_existe.jpg");
            view.refresh();
            model.setAvatarPath("/avatars/La_dama.jpg");
            view.refresh();
            model.setPlayerName(null);
            model.setAvatarPath(null);
            view.refresh();
            model.setPlayerName("El_Gallo");
            model.setAvatarPath("/avatars/El_Gallo.jpg");
            model.setTurnIndicator(true);
            view.refresh();
        } catch (RuntimeException ex) {
            headerOk = false;
            ex.printStackTrace();
        }
        check(headerOk, "HandView.refresh con cambios de nombre/avatar/turno no lanza");
        check(hasLabelWithText(view, "El_Gallo") && hasLabelWithText(view, "Turno de El_Gallo"),
                "HandView refleja el estado actual del modelo en la cabecera");

        model.setTiles(Arrays.asList(t1, t2, t3));
        HandController controller = new HandController(model, view);
        check(controller.getModel() == model && controller.getView() == view,
                "HandController expone model y view recibidos");
        List<TileView> views = view.getTileViews();
        check(views.size() == 3, "HandView crea 3 TileView desde HandModel (creo " + views.size() + ")");
        boolean idsOk = views.size() == 3
                && views.get(0).getTile().getId() == 1
                && views.get(1).getTile().getId() == 2
                && views.get(2).getTile().getId() == 3;
        check(idsOk, "Las TileView corresponden a las fichas del modelo en orden");

        AtomicReference<Tile> received = new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();
        controller.setOnTileSelectedListener(tile -> {
            received.set(tile);
            calls.incrementAndGet();
        });

        click(views.get(1));
        check(received.get() == t2 && calls.get() == 1,
                "Clic izquierdo en TileView notifica al listener con la ficha");
        check(model.getSelectedTile() == t2, "Clic en TileView actualiza model.selectedTile");
        check(views.get(1).isSelected() && !views.get(0).isSelected() && !views.get(2).isSelected(),
                "Clic en TileView refresca la seleccion visual");

        // Clic derecho ignorado.
        clickWithButton(views.get(0), MouseEvent.BUTTON3);
        check(calls.get() == 1 && model.getSelectedTile() == t2,
                "Clic derecho no selecciona ni notifica");

        // setInputEnabled(false): el controlador ignora clics.
        model.setInputEnabled(false);
        view.refresh();
        click(views.get(0));
        check(calls.get() == 1 && model.getSelectedTile() == t2,
                "Con inputEnabled=false el clic no actualiza el modelo ni notifica");
        check(!views.get(0).isSelected(), "Con inputEnabled=false el clic no altera la seleccion visual");
        model.setInputEnabled(true);
        view.refresh();
        click(views.get(0));
        check(calls.get() == 2 && received.get() == t1 && model.getSelectedTile() == t1,
                "Al reactivar inputEnabled=true el clic vuelve a notificar");

        // Seleccion por id desde el modelo.
        model.setSelectedTile(t3);
        view.refresh();
        check(!views.get(0).isSelected() && !views.get(1).isSelected() && views.get(2).isSelected(),
                "HandView.refresh marca isSelected() en la TileView con id 3");
        model.setSelectedTile(tile(1, 3, 5));
        view.refresh();
        check(views.get(0).isSelected() && !views.get(1).isSelected() && !views.get(2).isSelected(),
                "La seleccion visual compara por getId()");
        model.setSelectedTile(null);
        view.refresh();
        check(!views.get(0).isSelected() && !views.get(1).isSelected() && !views.get(2).isSelected(),
                "selectedTile=null limpia la seleccion visual");

        // Reconstruccion al cambiar el modelo y refrescar directamente la vista:
        // el controlador debe enganchar automaticamente las nuevas TileView.
        model.setTiles(Arrays.asList(t1, t3));
        view.refresh();
        List<TileView> rebuilt = view.getTileViews();
        check(rebuilt.size() == 2, "HandView reconstruye las TileView al cambiar las fichas del modelo");
        boolean anySelected = false;
        for (TileView tv : rebuilt) {
            anySelected |= tv.isSelected();
        }
        check(!anySelected && model.getSelectedTile() == null,
                "Reconstruir la mano limpia la seleccion");
        int callsBefore = calls.get();
        click(rebuilt.get(1));
        check(calls.get() == callsBefore + 1 && received.get() == t3 && model.getSelectedTile() == t3,
                "Tras reconstruir, HandController sigue gestionando los clics de las nuevas TileView");

        // Sin fichas: etiqueta "Sin fichas" y ninguna TileView.
        model.setTiles(Collections.emptyList());
        view.refresh();
        check(view.getTileViews().isEmpty(), "Mano vacia elimina todas las TileView");
        check(hasLabelWithText(view, "Sin fichas"), "Mano vacia muestra la etiqueta 'Sin fichas'");

        // Render de la vista.
        boolean renderOk = true;
        try {
            model.setTiles(Arrays.asList(t1, t2, t3));
            model.setTurnIndicator(true);
            model.setInputEnabled(true);
            model.setSelectedTile(t2);
            view.refresh();
            BufferedImage img1 = render(view, 1000, 160);
            check(hasVisiblePixels(img1), "Render de HandView (turno activo, input activo) pinta pixeles");

            model.setTurnIndicator(false);
            model.setInputEnabled(false);
            view.refresh();
            BufferedImage img2 = render(view, 1000, 160);
            check(hasVisiblePixels(img2), "Render de HandView (sin turno, input desactivado) pinta pixeles");

            model.setTiles(Collections.emptyList());
            model.setInputEnabled(true);
            view.refresh();
            BufferedImage img3 = render(view, 1000, 160);
            check(hasVisiblePixels(img3), "Render de HandView vacio pinta pixeles");
        } catch (RuntimeException ex) {
            renderOk = false;
            ex.printStackTrace();
        }
        check(renderOk, "Renderizar HandView a BufferedImage no lanza excepciones");
    }

    private static void testHandComponent() {
        Tile t1 = tile(1, 3, 5);
        Tile t2 = tile(2, 6, 6);
        Tile t3 = tile(3, 0, 4);
        List<Tile> hand = Arrays.asList(t1, t2, t3);

        HandComponent component = new HandComponent();
        HandModel model = component.getHandModel();
        HandView view = component.getHandView();
        HandController controller = component.getHandController();
        check(model != null && view != null && controller != null,
                "HandComponent expone HandModel, HandView y HandController");
        check(view.getModel() == model, "HandComponent conecta la vista con su modelo");
        check(controller.getModel() == model && controller.getView() == view,
                "HandComponent conecta el controlador con modelo y vista");

        component.setPlayerName("El_Gallo");
        check("El_Gallo".equals(model.getPlayerName()) && hasLabelWithText(view, "El_Gallo"),
                "HandComponent.setPlayerName actualiza modelo y vista");
        component.setAvatarPath("/avatars/El_Gallo.jpg");
        check("/avatars/El_Gallo.jpg".equals(model.getAvatarPath()),
                "HandComponent.setAvatarPath actualiza el modelo");
        boolean headerOk = true;
        try {
            component.setTurnIndicator(true);
            component.setTurnIndicator(false);
            component.setTurnIndicator(true);
        } catch (RuntimeException ex) {
            headerOk = false;
        }
        check(headerOk && model.isTurnIndicator() && hasLabelWithText(view, "Turno de El_Gallo"),
                "HandComponent.setTurnIndicator actualiza modelo, vista y no lanza");

        component.setTiles(hand);
        check(model.getTiles().size() == 3 && component.getTiles().size() == 3,
                "HandComponent.setTiles actualiza el modelo");
        List<TileView> views = view.getTileViews();
        check(views.size() == 3, "HandComponent.setTiles crea 3 TileView en la vista");

        AtomicReference<Tile> received = new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();
        component.setOnTileSelectedListener(tile -> {
            received.set(tile);
            calls.incrementAndGet();
        });
        click(views.get(0));
        check(received.get() == t1 && calls.get() == 1 && model.getSelectedTile() == t1
                && views.get(0).isSelected(), "Clic en TileView via HandComponent notifica y selecciona");

        component.setInputEnabled(false);
        check(!model.isInputEnabled(), "HandComponent.setInputEnabled(false) actualiza el modelo");
        click(views.get(1));
        check(calls.get() == 1 && model.getSelectedTile() == t1,
                "Con HandComponent.setInputEnabled(false) el clic se ignora");
        component.setInputEnabled(true);
        click(views.get(1));
        check(calls.get() == 2 && received.get() == t2 && model.getSelectedTile() == t2,
                "Con HandComponent.setInputEnabled(true) el clic vuelve a funcionar");

        component.setSelectedTile(t3);
        check(model.getSelectedTile() == t3 && views.get(2).isSelected()
                && !views.get(0).isSelected() && !views.get(1).isSelected(),
                "HandComponent.setSelectedTile selecciona visualmente por id");
        component.setSelectedTile(tile(1, 3, 5));
        check(views.get(0).isSelected() && !views.get(1).isSelected() && !views.get(2).isSelected(),
                "HandComponent.setSelectedTile compara por getId()");
        component.setSelectedTile(null);
        boolean anySelected = false;
        for (TileView tv : view.getTileViews()) {
            anySelected |= tv.isSelected();
        }
        check(model.getSelectedTile() == null && !anySelected,
                "HandComponent.setSelectedTile(null) limpia la seleccion");

        component.setSelectedTile(t2);
        component.setTiles(Arrays.asList(t1, t3));
        check(view.getTileViews().size() == 2 && model.getSelectedTile() == null,
                "HandComponent.setTiles reconstruye TileView y limpia la seleccion");
        anySelected = false;
        for (TileView tv : view.getTileViews()) {
            anySelected |= tv.isSelected();
        }
        check(!anySelected, "Tras setTiles ninguna TileView queda seleccionada");

        component.setTiles(Collections.emptyList());
        check(view.getTileViews().isEmpty() && hasLabelWithText(view, "Sin fichas"),
                "HandComponent.setTiles vacio muestra 'Sin fichas' y ninguna TileView");
        component.setTiles(null);
        check(view.getTileViews().isEmpty() && hasLabelWithText(view, "Sin fichas"),
                "HandComponent.setTiles(null) se trata como mano vacia sin lanzar");

        boolean renderOk = true;
        try {
            component.refresh();
            component.setTiles(hand);
            component.setTurnIndicator(true);
            BufferedImage imgFilled = render(view, 1000, 160);
            check(hasVisiblePixels(imgFilled), "Render de HandComponent con fichas pinta pixeles");
            component.setInputEnabled(false);
            BufferedImage imgDisabled = render(view, 1000, 160);
            check(hasVisiblePixels(imgDisabled), "Render de HandComponent atenuado pinta pixeles");
            component.setInputEnabled(true);
            component.setTiles(Collections.emptyList());
            BufferedImage imgEmpty = render(view, 1000, 160);
            check(hasVisiblePixels(imgEmpty), "Render de HandComponent vacio pinta pixeles");
        } catch (RuntimeException ex) {
            renderOk = false;
            ex.printStackTrace();
        }
        check(renderOk, "Renderizar HandComponent a BufferedImage no lanza excepciones");
    }

    private static void testHandComponentManyTiles() {
        HandComponent component = new HandComponent();
        component.setPlayerName("La_dama");
        component.setAvatarPath("/avatars/La_dama.jpg");
        List<Tile> all = new ArrayList<>();
        for (int i = 1; i <= 28; i++) {
            all.add(tile(i, i % 7, (i * 3) % 7));
        }
        boolean ok = true;
        try {
            component.setTiles(all);
            List<TileView> views = component.getHandView().getTileViews();
            check(views.size() == 28, "HandComponent soporta 28 fichas (creo " + views.size() + " TileView)");
            BufferedImage img = render(component.getHandView(), 1000, 160);
            check(hasVisiblePixels(img), "Render de HandComponent con 28 fichas pinta pixeles");
            component.setSelectedTile(all.get(27));
            check(views.get(27).isSelected() && !views.get(0).isSelected(),
                    "Con 28 fichas la ultima puede seleccionarse visualmente");
            AtomicReference<Tile> received = new AtomicReference<>();
            component.setOnTileSelectedListener(received::set);
            click(views.get(27));
            check(received.get() == all.get(27) && component.getHandModel().getSelectedTile() == all.get(27),
                    "Con 28 fichas el clic en la ultima ficha notifica y actualiza el modelo");
        } catch (RuntimeException ex) {
            ok = false;
            ex.printStackTrace();
        }
        check(ok, "HandComponent con 28 fichas no lanza excepciones");
    }

    // ---------------------------------------------------------- TARJETA

    private static void testPlayerInfoModel() {
        PlayerProfile profile = new PlayerProfile("El_Gallo");
        PlayerInfoModel model = new PlayerInfoModel(profile);
        check(model.getProfile() == profile, "PlayerInfoModel.getProfile devuelve el perfil");
        check(model.getTileCount() == 0, "PlayerInfoModel inicia con tileCount=0");
        check(!model.isActiveTurn(), "PlayerInfoModel inicia con activeTurn=false");
        check(model.getPoints() == null, "PlayerInfoModel inicia con points=null");
        check(!model.isWinner(), "PlayerInfoModel inicia con winner=false");
        check("El_Gallo".equals(model.getDisplayName()), "PlayerInfoModel.getDisplayName usa el nombre del perfil");
        check("/avatars/El_Gallo.jpg".equals(model.getAvatarResourcePath()),
                "PlayerInfoModel.getAvatarResourcePath resuelve el avatar del perfil");

        model.setTileCount(7);
        check(model.getTileCount() == 7, "PlayerInfoModel.setTileCount/getTileCount");
        model.setActiveTurn(true);
        check(model.isActiveTurn(), "PlayerInfoModel.setActiveTurn(true)");
        model.setPoints(12);
        check(Integer.valueOf(12).equals(model.getPoints()), "PlayerInfoModel.setPoints(12)");
        model.setWinner(true);
        check(model.isWinner(), "PlayerInfoModel.setWinner(true)");
        model.setActiveTurn(false);
        check(!model.isActiveTurn(), "PlayerInfoModel.setActiveTurn(false)");
        model.setWinner(false);
        check(!model.isWinner(), "PlayerInfoModel.setWinner(false)");
        model.setPoints(null);
        check(model.getPoints() == null && model.getTileCount() == 7,
                "PlayerInfoModel.setPoints(null) conserva el ultimo tileCount");

        PlayerInfoModel empty = new PlayerInfoModel(null);
        check("Jugador".equals(empty.getDisplayName()) && empty.getAvatarResourcePath() == null,
                "PlayerInfoModel con perfil null usa valores por defecto sin lanzar");
    }

    private static void testPlayerInfoControllerAndView() {
        PlayerProfile profile = new PlayerProfile("El_Gallo");
        PlayerInfoModel model = new PlayerInfoModel(profile);
        PlayerInfoPanel panel = new PlayerInfoPanel(model);
        check(panel.getModel() == model, "PlayerInfoPanel.getModel devuelve el modelo recibido");
        boolean prefOk = panel.getPreferredSize().width == 204
                && panel.getPreferredSize().height >= 90
                && panel.getPreferredSize().height <= 110;
        check(prefOk, "PlayerInfoPanel tamano preferido ~204x96 (fue "
                + panel.getPreferredSize().width + "x" + panel.getPreferredSize().height + ")");
        check(!panel.isOpaque(), "PlayerInfoPanel debe ser no opaco para pintar tarjeta redondeada");
        check(hasLabelWithText(panel, "El_Gallo"), "PlayerInfoPanel muestra el nombre del perfil");
        check(hasLabelWithText(panel, "Fichas: 0"), "PlayerInfoPanel inicia con Fichas: 0");

        PlayerInfoController controller = new PlayerInfoController(model, panel);
        check(controller.getModel() == model && controller.getView() == panel,
                "PlayerInfoController expone model y view recibidos");

        boolean apiOk = true;
        try {
            controller.setTileCount(7);
            check(model.getTileCount() == 7 && hasLabelWithText(panel, "Fichas: 7"),
                    "Controller.setTileCount(7) actualiza modelo y vista");

            controller.setActiveTurn(true);
            check(model.isActiveTurn() && hasLabelWithText(panel, "TURNO"),
                    "Controller.setActiveTurn(true) muestra insignia TURNO");
            controller.setActiveTurn(false);
            check(!model.isActiveTurn() && !hasLabelWithText(panel, "TURNO"),
                    "Controller.setActiveTurn(false) oculta insignia TURNO");

            controller.setPoints(12);
            check(Integer.valueOf(12).equals(model.getPoints()) && hasLabelWithText(panel, "Puntos: 12"),
                    "Controller.setPoints(12) muestra 'Puntos: 12'");
            controller.setTileCount(5);
            check(model.getTileCount() == 5 && hasLabelWithText(panel, "Puntos: 12"),
                    "setTileCount con puntos activos guarda el conteo sin ocultar 'Puntos: 12'");
            controller.setPoints(null);
            check(model.getPoints() == null && hasLabelWithText(panel, "Fichas: 5"),
                    "Controller.setPoints(null) vuelve a 'Fichas: N' con el ultimo conteo (5)");
            controller.setTileCount(7);
            controller.setPoints(3);
            controller.setPoints(null);
            check(hasLabelWithText(panel, "Fichas: 7"),
                    "setTileCount(7) se conserva tras setPoints(3) y setPoints(null)");

            controller.setWinner(true);
            check(model.isWinner() && hasLabelWithText(panel, "GANADOR"),
                    "Controller.setWinner(true) muestra insignia GANADOR");
            controller.setActiveTurn(true);
            check(hasLabelWithText(panel, "GANADOR"), "Con ganador activo la insignia GANADOR prevalece");
            controller.setActiveTurn(false);
            controller.setWinner(false);
            check(!model.isWinner() && !hasLabelWithText(panel, "GANADOR"),
                    "Controller.setWinner(false) oculta insignia GANADOR");

            controller.refresh();
        } catch (RuntimeException ex) {
            apiOk = false;
            ex.printStackTrace();
        }
        check(apiOk, "PlayerInfoController no lanza excepciones");

        boolean renderOk = true;
        try {
            BufferedImage img1 = render(panel, 204, 96);
            check(hasVisiblePixels(img1), "Render de PlayerInfoPanel idle pinta pixeles");
            controller.setActiveTurn(true);
            BufferedImage img2 = render(panel, 204, 96);
            check(hasVisiblePixels(img2), "Render de PlayerInfoPanel en turno pinta pixeles");
            controller.setActiveTurn(false);
            controller.setPoints(42);
            controller.setWinner(true);
            BufferedImage img3 = render(panel, 204, 96);
            check(hasVisiblePixels(img3), "Render de PlayerInfoPanel ganador con puntos pinta pixeles");
        } catch (RuntimeException ex) {
            renderOk = false;
            ex.printStackTrace();
        }
        check(renderOk, "Renderizar PlayerInfoPanel a BufferedImage no lanza excepciones");
    }

    private static void testPlayerInfoComponent() {
        PlayerProfile profile = new PlayerProfile("El_diablito");
        PlayerInfoComponent component = new PlayerInfoComponent(profile);
        PlayerInfoModel model = component.getPlayerInfoModel();
        PlayerInfoPanel panel = component.getPlayerInfoPanel();
        PlayerInfoController controller = component.getPlayerInfoController();
        check(model != null && panel != null && controller != null,
                "PlayerInfoComponent expone model, panel y controller");
        check(panel.getModel() == model, "PlayerInfoComponent conecta panel y modelo");
        check(controller.getModel() == model && controller.getView() == panel,
                "PlayerInfoComponent conecta controller con modelo y panel");
        check(component.getProfile() == profile && model.getProfile() == profile,
                "PlayerInfoComponent.getProfile devuelve el perfil recibido");
        check(hasLabelWithText(panel, "El_diablito") && hasLabelWithText(panel, "Fichas: 0"),
                "PlayerInfoComponent inicia mostrando nombre y Fichas: 0");

        boolean apiOk = true;
        try {
            component.setTileCount(7);
            check(model.getTileCount() == 7 && hasLabelWithText(panel, "Fichas: 7"),
                    "PlayerInfoComponent.setTileCount(7) actualiza modelo y panel");
            component.setActiveTurn(true);
            check(model.isActiveTurn() && hasLabelWithText(panel, "TURNO"),
                    "PlayerInfoComponent.setActiveTurn(true) muestra TURNO");
            component.setActiveTurn(false);
            check(!model.isActiveTurn() && !hasLabelWithText(panel, "TURNO"),
                    "PlayerInfoComponent.setActiveTurn(false) oculta TURNO");
            component.setPoints(12);
            check(Integer.valueOf(12).equals(model.getPoints()) && hasLabelWithText(panel, "Puntos: 12"),
                    "PlayerInfoComponent.setPoints(12) muestra Puntos: 12");
            component.setPoints(null);
            check(model.getPoints() == null && hasLabelWithText(panel, "Fichas: 7"),
                    "PlayerInfoComponent.setPoints(null) restaura Fichas: 7");
            component.setWinner(true);
            check(model.isWinner() && hasLabelWithText(panel, "GANADOR"),
                    "PlayerInfoComponent.setWinner(true) muestra GANADOR");
            component.setWinner(false);
            check(!model.isWinner() && !hasLabelWithText(panel, "GANADOR"),
                    "PlayerInfoComponent.setWinner(false) oculta GANADOR");
            component.refresh();
        } catch (RuntimeException ex) {
            apiOk = false;
            ex.printStackTrace();
        }
        check(apiOk, "API de PlayerInfoComponent no lanza excepciones");

        boolean renderOk = true;
        try {
            BufferedImage img1 = render(panel, 204, 96);
            check(hasVisiblePixels(img1), "Render de PlayerInfoComponent idle pinta pixeles");
            component.setActiveTurn(true);
            BufferedImage img2 = render(panel, 204, 96);
            check(hasVisiblePixels(img2), "Render de PlayerInfoComponent en turno pinta pixeles");
            component.setActiveTurn(false);
            component.setPoints(45);
            component.setWinner(true);
            BufferedImage img3 = render(panel, 204, 96);
            check(hasVisiblePixels(img3), "Render de PlayerInfoComponent ganador pinta pixeles");
        } catch (RuntimeException ex) {
            renderOk = false;
            ex.printStackTrace();
        }
        check(renderOk, "Renderizar PlayerInfoComponent a BufferedImage no lanza excepciones");

        boolean isolatedOk = true;
        try {
            PlayerInfoComponent other = new PlayerInfoComponent(new PlayerProfile("El_sol"));
            check(other.getPlayerInfoModel() != model && other.getPlayerInfoPanel() != panel,
                    "Cada PlayerInfoComponent crea su propio modelo y panel");
            check(hasLabelWithText(other.getPlayerInfoPanel(), "El_sol")
                    && hasLabelWithText(other.getPlayerInfoPanel(), "Fichas: 0"),
                    "Otro PlayerInfoComponent muestra su propio nombre y contador");
            PlayerInfoComponent nullProfile = new PlayerInfoComponent(null);
            nullProfile.setTileCount(3);
            BufferedImage img = render(nullProfile.getPlayerInfoPanel(), 204, 96);
            check(hasLabelWithText(nullProfile.getPlayerInfoPanel(), "Jugador")
                    && hasLabelWithText(nullProfile.getPlayerInfoPanel(), "Fichas: 3")
                    && hasVisiblePixels(img),
                    "PlayerInfoComponent con perfil null usa 'Jugador' y renderiza sin lanzar");
        } catch (RuntimeException ex) {
            isolatedOk = false;
            ex.printStackTrace();
        }
        check(isolatedOk, "Multiples PlayerInfoComponent son independientes y toleran perfil null");
    }

    // ------------------------------------------------------------- HELPERS

    private static void click(Component component) {
        clickWithButton(component, MouseEvent.BUTTON1);
    }

    private static void clickWithButton(Component component, int button) {
        long now = System.currentTimeMillis();
        int modifiers = button == MouseEvent.BUTTON1
                ? InputEvent.BUTTON1_DOWN_MASK
                : InputEvent.BUTTON3_DOWN_MASK;
        MouseEvent event = new MouseEvent(component, MouseEvent.MOUSE_CLICKED, now,
                modifiers, 10, 10, 1, false, button);
        component.dispatchEvent(event);
    }

    private static <T extends Component> List<T> findComponents(Component root, Class<T> type) {
        List<T> result = new ArrayList<>();
        collectComponents(root, type, result);
        return result;
    }

    private static <T extends Component> void collectComponents(Component component, Class<T> type,
            List<T> result) {
        if (type.isInstance(component)) {
            result.add(type.cast(component));
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                collectComponents(child, type, result);
            }
        }
    }

    private static boolean hasLabelWithText(Component root, String expected) {
        List<JLabel> labels = findComponents(root, JLabel.class);
        for (JLabel label : labels) {
            String text = label.getText();
            if (text != null && text.contains(expected)) {
                return true;
            }
        }
        return false;
    }

    private static BufferedImage render(JPanel panel, int width, int height) {
        panel.setSize(width, height);
        layoutRecursively(panel);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            panel.paint(g2);
        } finally {
            g2.dispose();
        }
        return image;
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }

    private static boolean hasVisiblePixels(BufferedImage image) {
        int step = 4;
        for (int y = 0; y < image.getHeight(); y += step) {
            for (int x = 0; x < image.getWidth(); x += step) {
                if ((image.getRGB(x, y) >>> 24) > 0) {
                    return true;
                }
            }
        }
        return false;
    }
}
