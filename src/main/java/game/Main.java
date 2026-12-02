package game;

import com.jme3.app.SimpleApplication;
import com.jme3.asset.TextureKey;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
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

public class Main extends SimpleApplication implements ActionListener {
    private static final int TILE_SIZE = 16;
    private static final int SPRITE_WIDTH = 16;
    private static final int SPRITE_HEIGHT = 24;
    private static final int SPRITE_FRAMES = 3;

    private final Node room = new Node("Tile map");
    private final ArrayList<String> heldKeys = new ArrayList<>();
    private final Material[][] characterArt = new Material[4][SPRITE_FRAMES];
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
        player.update(Math.min(tpf, 0.1f), movementDirection());
        drawPlayer();
    }

    @Override
    public void loseFocus() {
        heldKeys.clear();
        super.loseFocus();
    }

    private void bindControls() {
        bindKey("up", KeyInput.KEY_UP);
        bindKey("down", KeyInput.KEY_DOWN);
        bindKey("left", KeyInput.KEY_LEFT);
        bindKey("right", KeyInput.KEY_RIGHT);
        bindKey("w", KeyInput.KEY_W);
        bindKey("s", KeyInput.KEY_S);
        bindKey("a", KeyInput.KEY_A);
        bindKey("d", KeyInput.KEY_D);
    }

    private void bindKey(String name, int keyCode) {
        inputManager.addMapping(name, new KeyTrigger(keyCode));
        inputManager.addListener(this, name);
    }

    @Override
    public void onAction(String name, boolean pressed, float tpf) {
        heldKeys.remove(name);
        if (pressed) {
            heldKeys.add(name);
        }
    }

    private int movementDirection() {
        if (heldKeys.isEmpty()) {
            return Walker.NO_INPUT;
        }
        // If two keys are down, use the one pressed most recently.
        String key = heldKeys.get(heldKeys.size() - 1);
        if (key.equals("up") || key.equals("w")) {
            return Walker.NORTH;
        } else if (key.equals("down") || key.equals("s")) {
            return Walker.SOUTH;
        } else if (key.equals("left") || key.equals("a")) {
            return Walker.WEST;
        } else if (key.equals("right") || key.equals("d")) {
            return Walker.EAST;
        }
        return Walker.NO_INPUT;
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
        float scale = Math.min((float) windowWidth / roomWidth, (float) windowHeight / roomHeight);
        // Use whole multiples of a pixel whenever the window can fit the room at native size.
        if (scale >= 1f) {
            scale = (int) scale;
        }
        room.setLocalScale(scale);
        float left = (float) Math.floor((windowWidth - roomWidth * scale) / 2f);
        float bottom = (float) Math.floor((windowHeight - roomHeight * scale) / 2f);
        room.setLocalTranslation(left, bottom, 0f);
    }

    private void drawTiles() {
        Material[] materials = new Material[TileMap.TILE_NAMES.length];
        for (int i = 0; i < materials.length; i++) {
            materials[i] = pixelMaterial("tiles/" + TileMap.TILE_NAMES[i] + ".png");
        }
        Quad mesh = new Quad(TILE_SIZE, TILE_SIZE);
        for (int row = 0; row < map.height(); row++) {
            for (int column = 0; column < map.width(); column++) {
                Geometry tile = new Geometry("Ground tile", mesh);
                tile.setMaterial(materials[map.tileNumber(column, row)]);
                tile.setLocalTranslation(column * TILE_SIZE, pixelY(row), 0f);
                room.attachChild(tile);
            }
        }
    }

    private void createPlayer() {
        player = new Walker(map);
        // These names follow the direction numbers in Walker.
        String[] directions = {"south", "west", "east", "north"};
        for (int direction = 0; direction < directions.length; direction++) {
            for (int frame = 0; frame < SPRITE_FRAMES; frame++) {
                String name = directions[direction] + "-" + frame;
                Material material = pixelMaterial("hero/" + name + ".png");
                RenderState renderState = material.getAdditionalRenderState();
                renderState.setBlendMode(BlendMode.Alpha);
                renderState.setDepthWrite(false);
                characterArt[direction][frame] = material;
            }
        }
        sprite = new Geometry("Player", new Quad(SPRITE_WIDTH, SPRITE_HEIGHT));
        sprite.setQueueBucket(RenderQueue.Bucket.Transparent);
        room.attachChild(sprite);
    }

    private void drawPlayer() {
        sprite.setMaterial(characterArt[player.facing()][player.frame()]);
        float centerX = (player.column() + 0.5f) * TILE_SIZE;
        sprite.setLocalTranslation(Math.round(centerX - SPRITE_WIDTH / 2f),
                Math.round(pixelY(player.row()) + 2f), 1f);
    }

    private float pixelY(float row) {
        return (map.height() - 1 - row) * TILE_SIZE;
    }

    private Material pixelMaterial(String path) {
        TextureKey key = new TextureKey("art/" + path, true);
        key.setGenerateMips(false);
        Texture image = assetManager.loadTexture(key);
        image.setMagFilter(Texture.MagFilter.Nearest);
        image.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setTexture("ColorMap", image);
        return material;
    }
}
