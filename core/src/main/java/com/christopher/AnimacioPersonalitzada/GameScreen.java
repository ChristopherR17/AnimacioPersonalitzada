package com.christopher.AnimacioPersonalitzada;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class GameScreen implements Screen {

    private Main game;
    private OrthographicCamera camera;

    // Animación
    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> jumpAnimation;
    private Texture characterSheet;
    private String currentAnimation = "walk";

    // Posición del personaje
    private float posX, posY;
    private boolean facingRight = true;

    // Movimiento y física
    private float velocityX = 0;
    private float velocityY = 0;
    private final float SPEED = 300f;
    private final float GRAVITY = -800f;
    private final float JUMP_POWER = 400f;
    private boolean isGrounded = true;

    // Tiempo de animación
    private float stateTime = 0;

    // Background
    private Texture background;
    private TextureRegion backgroundRegion;
    private float bgScrollX = 0;

    // Zonas táctiles
    private Rectangle leftZone, rightZone, upZone;

    private static final int IDLE = 0;
    private static final int LEFT = 1;
    private static final int RIGHT = 2;
    private static final int JUMP = 3;

    public GameScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Main.SCR_WIDTH, Main.SCR_HEIGHT);

        setupAnimations();
        //setupBackground();
        setupTouchZones();

        // Posición inicial
        posX = Main.SCR_WIDTH / 2f - 200;
        posY = Main.SCR_HEIGHT / 2f;
    }

    private void setupAnimations() {
        // Cargar tu spritesheet
        characterSheet = new Texture(Gdx.files.internal("image.jpg"));

        // Configuración para 3 filas x 6 columnas
        int FRAME_COLS = 6;
        int FRAME_ROWS = 3;

        // Calcular tamaño de cada frame
        int frameWidth = characterSheet.getWidth() / FRAME_COLS;   // 4946 / 6 = 824px
        int frameHeight = characterSheet.getHeight() / FRAME_ROWS; // 4775 / 3 = 1591px

        // Dividir toda la spritesheet
        TextureRegion[][] tmp = TextureRegion.split(characterSheet, frameWidth, frameHeight);

        // Fila 0: Caminar (6 frames)
        TextureRegion[] walkFrames = new TextureRegion[6];
        for (int i = 0; i < 6; i++) {
            walkFrames[i] = tmp[0][i];
        }

        // Fila 1: Saltar (6 frames)
        TextureRegion[] jumpFrames = new TextureRegion[6];
        for (int i = 0; i < 6; i++) {
            jumpFrames[i] = tmp[1][i];
        }

        // Fila 2: (podría ser otra animación, como caer o atacar)
        // Si quieres usarla, descomenta:
        // TextureRegion[] otherFrames = new TextureRegion[6];
        // for (int i = 0; i < 6; i++) {
        //     otherFrames[i] = tmp[2][i];
        // }

        // Crear animaciones
        float WALK_FRAME_DURATION = 0.05f;   // 20 FPS para caminar
        float JUMP_FRAME_DURATION = 0.04f;   // 25 FPS para saltar

        walkAnimation = new Animation<>(WALK_FRAME_DURATION, walkFrames);
        jumpAnimation = new Animation<>(JUMP_FRAME_DURATION, jumpFrames);
    }

    private void setupBackground() {
        // Crea un fondo simple o carga una imagen
        background = new Texture(Gdx.files.internal("background.jpg"));
        if (background != null) {
            background.setWrap(Texture.TextureWrap.MirroredRepeat, Texture.TextureWrap.MirroredRepeat);
            backgroundRegion = new TextureRegion(background);
        }
        bgScrollX = 0f;
    }

    private void setupTouchZones() {
        float w = Main.SCR_WIDTH;
        float h = Main.SCR_HEIGHT;

        leftZone = new Rectangle(0, 0, w / 3, h);
        rightZone = new Rectangle(w * 2 / 3, 0, w / 3, h);
        upZone = new Rectangle(w / 3, h * 2 / 3, w / 3, h / 3);
    }

    private int getTouchDirection() {
        for (int i = 0; i < 10; i++) {
            if (Gdx.input.isTouched(i)) {
                Vector3 touchPos = new Vector3();
                touchPos.set(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                camera.unproject(touchPos);

                if (leftZone.contains(touchPos.x, touchPos.y)) return LEFT;
                if (rightZone.contains(touchPos.x, touchPos.y)) return RIGHT;
                if (upZone.contains(touchPos.x, touchPos.y)) return JUMP;
            }
        }
        return IDLE;
    }

    private void handleInput() {
        // Teclado
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            velocityX = -SPEED;
            facingRight = false;
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            velocityX = SPEED;
            facingRight = true;
        } else {
            velocityX = 0;
        }

        // Salto con tecla SPACE o UP
        if ((Gdx.input.isKeyJustPressed(Input.Keys.SPACE) ||
            Gdx.input.isKeyJustPressed(Input.Keys.UP)) && isGrounded) {
            velocityY = JUMP_POWER;
            isGrounded = false;
        }

        // Control táctil
        int touchDir = getTouchDirection();
        if (touchDir == LEFT) {
            velocityX = -SPEED;
            facingRight = false;
        } else if (touchDir == RIGHT) {
            velocityX = SPEED;
            facingRight = true;
        } else if (touchDir == JUMP && isGrounded) {
            velocityY = JUMP_POWER;
            isGrounded = false;
        }
    }

    private void updatePhysics(float delta) {
        // Aplicar gravedad
        velocityY += GRAVITY * delta;

        // Actualizar posición
        posX += velocityX * delta;
        posY += velocityY * delta;

        // Colisión con el suelo
        if (posY <= 0) {
            posY = 0;
            velocityY = 0;
            isGrounded = true;
        }

        // Colisión con el techo (opcional)
        if (posY + getCurrentFrame().getRegionHeight() > Main.SCR_HEIGHT) {
            posY = Main.SCR_HEIGHT - getCurrentFrame().getRegionHeight();
            velocityY = 0;
        }

        // Límites laterales
        posX = Math.max(0, Math.min(posX, Main.SCR_WIDTH - getCurrentFrame().getRegionWidth()));

        // Seleccionar animación actual
        if (!isGrounded) {
            currentAnimation = "jump";
        } else if (velocityX != 0) {
            currentAnimation = "walk";
        } else {
            currentAnimation = "walk"; // Si tienes idle, cámbialo aquí
        }
    }

    private void updateBackground() {
        if (background != null && velocityX != 0) {
            bgScrollX += velocityX * Gdx.graphics.getDeltaTime();
            if (bgScrollX >= background.getWidth()) bgScrollX -= background.getWidth();
            if (bgScrollX < 0) bgScrollX += background.getWidth();

            backgroundRegion.setRegion((int)bgScrollX, 0, Main.SCR_WIDTH, Main.SCR_HEIGHT);
        }
    }

    private TextureRegion getCurrentFrame() {
        stateTime += Gdx.graphics.getDeltaTime();

        if (currentAnimation.equals("jump")) {
            return jumpAnimation.getKeyFrame(stateTime, true);
        } else {
            return walkAnimation.getKeyFrame(stateTime, true);
        }
    }

    @Override
    public void render(float delta) {
        // Limpiar pantalla
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Actualizar
        handleInput();
        updatePhysics(delta);
        updateBackground();

        // Configurar cámara
        camera.update();
        game.batch.setProjectionMatrix(camera.combined);

        // Dibujar
        game.batch.begin();

        // Dibujar fondo
        if (background != null) {
            //game.batch.draw(backgroundRegion, 0, 0);
        }

        // Dibujar personaje
        TextureRegion currentFrame = getCurrentFrame();
        float scaleX = facingRight ? 1f : -1f;

        // Escalar el personaje porque es muy grande (824x1591)
        float scale = 0.3f;  // Reducir al 30% del tamaño original
        float drawWidth = currentFrame.getRegionWidth() * scale;
        float drawHeight = currentFrame.getRegionHeight() * scale;

        game.batch.draw(currentFrame, posX, posY,
            drawWidth / 2, 0,
            drawWidth, drawHeight,
            scaleX, 1f, 0);

        game.batch.end();
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        characterSheet.dispose();
        if (background != null) background.dispose();
    }
}
