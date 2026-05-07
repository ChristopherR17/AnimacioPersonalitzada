package com.christopher.AnimacioPersonalitzada;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class GameScreen implements Screen {

    private Main game;
    private OrthographicCamera camera;

    private Texture characterSheet;

    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> jumpAnimation;

    private TextureRegion idleFrame;

    private float stateTime;

    private float posX;
    private float posY;

    private float velocityX;
    private float velocityY;

    private boolean facingRight = true;
    private boolean isGrounded = true;
    private boolean moving = false;

    private static final float SPEED = 220f;
    private static final float GRAVITY = -900f;
    private static final float JUMP_POWER = 450f;
    private static final float CHARACTER_HEIGHT = 135f;

    public GameScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Main.SCR_WIDTH, Main.SCR_HEIGHT);

        setupAnimations();

        posX = 100;
        posY = 0;

        stateTime = 0;
    }

    private void setupAnimations() {
        characterSheet = new Texture(Gdx.files.internal("image_transparente.png"));
        characterSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        int FRAME_COLS = 6;
        int FRAME_ROWS = 3;

        int frameWidth = characterSheet.getWidth() / FRAME_COLS;
        int frameHeight = characterSheet.getHeight() / FRAME_ROWS;

        TextureRegion[][] tmp = TextureRegion.split(characterSheet, frameWidth, frameHeight);

        idleFrame = tmp[2][0];

        // caminar
        TextureRegion[] walkFrames = new TextureRegion[6];
        for (int i = 0; i < 6; i++) {
            walkFrames[i] = tmp[0][i];
        }

        // salto
        TextureRegion[] jumpFrames = new TextureRegion[4];
        jumpFrames[0] = tmp[2][2];
        jumpFrames[1] = tmp[2][3];
        jumpFrames[2] = tmp[2][4];
        jumpFrames[3] = tmp[2][5];

        walkAnimation = new Animation<>(0.11f, walkFrames);
        walkAnimation.setPlayMode(Animation.PlayMode.LOOP);

        jumpAnimation = new Animation<>(0.12f, jumpFrames);
        jumpAnimation.setPlayMode(Animation.PlayMode.LOOP);
    }

    private void handleInput() {
        velocityX = 0;
        moving = false;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            velocityX = -SPEED;
            facingRight = false;
            moving = true;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            velocityX = SPEED;
            facingRight = true;
            moving = true;
        }

        if ((Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.UP)) && isGrounded) {

            velocityY = JUMP_POWER;
            isGrounded = false;
        }
    }

    private void update(float delta) {
        handleInput();

        velocityY += GRAVITY * delta;

        posX += velocityX * delta;
        posY += velocityY * delta;

        if (posY <= 0) {
            posY = 0;
            velocityY = 0;
            isGrounded = true;
        }

        TextureRegion currentFrame = getCurrentFrame();
        float scale = getScale(currentFrame);
        float drawWidth = currentFrame.getRegionWidth() * scale;

        if (posX < 0) {
            posX = 0;
        }

        if (posX + drawWidth > Main.SCR_WIDTH) {
            posX = Main.SCR_WIDTH - drawWidth;
        }

        stateTime += delta;
    }

    private TextureRegion getCurrentFrame() {
        if (!isGrounded) {
            return jumpAnimation.getKeyFrame(stateTime, true);
        }

        if (moving) {
            return walkAnimation.getKeyFrame(stateTime, true);
        }

        return idleFrame;
    }

    private float getScale(TextureRegion frame) {
        return CHARACTER_HEIGHT / frame.getRegionHeight();
    }

    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0.10f, 0.10f, 0.10f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);

        TextureRegion currentFrame = getCurrentFrame();

        float scale = getScale(currentFrame);
        float drawWidth = currentFrame.getRegionWidth() * scale;
        float drawHeight = currentFrame.getRegionHeight() * scale;

        game.batch.begin();

        if (facingRight) {
            game.batch.draw(
                currentFrame,
                posX,
                posY,
                drawWidth,
                drawHeight
            );
        } else {
            game.batch.draw(
                currentFrame,
                posX + drawWidth,
                posY,
                -drawWidth,
                drawHeight
            );
        }

        game.batch.end();
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        characterSheet.dispose();
    }
}
