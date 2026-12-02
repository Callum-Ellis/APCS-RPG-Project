package game;

import com.jme3.app.SimpleApplication;
import com.jme3.asset.TextureKey;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.jme3.system.AppSettings;
import com.jme3.texture.Texture;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;

import static game.Walker.Direction.*;

public class Main extends SimpleApplication {
    private static final int TILE_SIZE = 16;
    private static final int SPRITE_WIDTH = 16;
    private static final int SPRITE_HEIGHT = 24;
    private static final int SPRITE_FRAMES = 3;

    private enum MoveKey {
        UP(KeyInput.KEY_UP, NORTH), W(KeyInput.KEY_W, NORTH),
        DOWN(KeyInput.KEY_DOWN, SOUTH), S(KeyInput.KEY_S, SOUTH),
        LEFT(KeyInput.KEY_LEFT, WEST), A(KeyInput.KEY_A, WEST),
        RIGHT(KeyInput.KEY_RIGHT, EAST), D(KeyInput.KEY_D, EAST);

        final int keyCode;
        final Walker.Direction direction;

        MoveKey(int keyCode, Walker.Direction direction) {
            this.keyCode = keyCode;
            this.direction = direction;
        }
    }

    private final Node room = new Node("Tile map");
    private final List<MoveKey> heldKeys = new ArrayList<>();
    private final EnumMap<Walker.Direction, Material[]> characterArt = new EnumMap<>(Walker.Direction.class);
    private TileMap map;
    private Walker player;
    private Geometry sprite;
    private int windowWidth;
    private int windowHeight;

    public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setTitle("Awesome RPG");
        settings.setResolution(960, 576);
        settings.setResizable(true);
        settings.setRenderer(AppSettings.LWJGL_OPENGL32);
        settings.setVSync(true);

        Main game = new Main();
        game.setSettings(settings);
        game.setShowSettings(false);
        game.setDisplayFps(false);
        game.setDisplayStatView(false);
        game.start();
    }

    @Override
    public void simpleInitApp() {
        flyCam.setEnabled(false);
        viewPort.setBackgroundColor(new ColorRGBA(0.025f, 0.040f, 0.048f, 1f));
        cam.setParallelProjection(true);
        cam.setLocation(new Vector3f(0f, 0f, 10f));
        cam.lookAtDirection(Vector3f.UNIT_Z.negate(), Vector3f.UNIT_Y);

        try {
            map = TileMap.load("/maps/woodland.txt");
        } catch (IOException error) {
            throw new UncheckedIOException("Couldn't load the woodland room", error);
        }
        rootNode.attachChild(room);
        drawTiles();
        createPlayer();
        bindControls();
        fitRoomToWindow();
        drawPlayer();
    }

    @Override
    public void simpleUpdate(float tpf) {
        if (windowWidth != cam.getWidth() || windowHeight != cam.getHeight()) {
            fitRoomToWindow();
        }
        var direction = heldKeys.isEmpty() ? null : heldKeys.getLast().direction;
        player.update(Math.min(tpf, 0.1f), direction);
        drawPlayer();
    }

    @Override
    public void loseFocus() {
        heldKeys.clear();
        super.loseFocus();
    }

    private void bindControls() {
        ActionListener movement = (name, pressed, time) -> {
            MoveKey key = MoveKey.valueOf(name);
            heldKeys.remove(key);
            if (pressed) {
                heldKeys.add(key);
            }
        };
        for (MoveKey key : MoveKey.values()) {
            inputManager.addMapping(key.name(), new KeyTrigger(key.keyCode));
            inputManager.addListener(movement, key.name());
        }
    }

    private void fitRoomToWindow() {
        windowWidth = cam.getWidth();
        windowHeight = cam.getHeight();
        if (windowWidth <= 0 || windowHeight <= 0) {
            return;
        }
        cam.setFrustum(1f, 50f, 0f, windowWidth, windowHeight, 0f);

        int roomWidth = map.width() * TILE_SIZE;
        int roomHeight = map.height() * TILE_SIZE;
        float fit = Math.min((float) windowWidth / roomWidth, (float) windowHeight / roomHeight);
        // Use whole multiples of a pixel whenever the window can fit the room at native size.
        float scale = fit >= 1f ? (float) Math.floor(fit) : fit;
        room.setLocalScale(scale);
        room.setLocalTranslation((float) Math.floor((windowWidth - roomWidth * scale) / 2f),
                (float) Math.floor((windowHeight - roomHeight * scale) / 2f), 0f);
    }

    private void drawTiles() {
        var materials = new EnumMap<TileMap.Tile, Material>(TileMap.Tile.class);
        for (TileMap.Tile tile : TileMap.Tile.values()) {
            materials.put(tile, pixelMaterial("tiles/" + tile.asset + ".png"));
        }
        var mesh = new Quad(TILE_SIZE, TILE_SIZE);
        for (int row = 0; row < map.height(); row++) {
            for (int column = 0; column < map.width(); column++) {
                var tile = new Geometry("Ground tile", mesh);
                tile.setMaterial(materials.get(map.tileAt(column, row)));
                tile.setLocalTranslation(column * TILE_SIZE, pixelY(row), 0f);
                room.attachChild(tile);
            }
        }
    }

    private void createPlayer() {
        player = new Walker(map);
        for (Walker.Direction direction : Walker.Direction.values()) {
            Material[] frames = new Material[SPRITE_FRAMES];
            for (int frame = 0; frame < frames.length; frame++) {
                String name = direction.name().toLowerCase(Locale.ROOT) + "-" + frame;
                frames[frame] = pixelMaterial("hero/" + name + ".png");
                var renderState = frames[frame].getAdditionalRenderState();
                renderState.setBlendMode(BlendMode.Alpha);
                renderState.setDepthWrite(false);
            }
            characterArt.put(direction, frames);
        }
        sprite = new Geometry("Player", new Quad(SPRITE_WIDTH, SPRITE_HEIGHT));
        sprite.setQueueBucket(RenderQueue.Bucket.Transparent);
        room.attachChild(sprite);
    }

    private void drawPlayer() {
        sprite.setMaterial(characterArt.get(player.facing())[player.frame()]);
        float centerX = (player.column() + 0.5f) * TILE_SIZE;
        sprite.setLocalTranslation(Math.round(centerX - SPRITE_WIDTH / 2f),
                Math.round(pixelY(player.row()) + 2f), 1f);
    }

    private float pixelY(float row) {
        return (map.height() - 1 - row) * TILE_SIZE;
    }

    private Material pixelMaterial(String path) {
        var key = new TextureKey("art/" + path, true);
        key.setGenerateMips(false);
        Texture image = assetManager.loadTexture(key);
        image.setMagFilter(Texture.MagFilter.Nearest);
        image.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        var material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setTexture("ColorMap", image);
        return material;
    }
}
