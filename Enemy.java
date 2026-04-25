import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Enemy {
    protected static final int TILE_SIZE = 32;
    protected static final float FPS = 60.0f;

    public enum State {
        PATROL, CHASE, TELEGRAPH, ATTACK, HURT, DEAD
    }

    protected boolean isOnGround = false;
    protected boolean debugMode = false;

    protected float x;
    protected float y;
    protected float vx;
    protected float vy;
    protected int direction = 1;

    protected State currentState = State.PATROL;
    protected float stateTimer = 0;
    protected int health;

    protected BufferedImage[] attackFrames;
    protected BufferedImage[] patrolFrames;
    protected BufferedImage[] chaseFrames;
    protected BufferedImage[] telegraphFrames;
    protected BufferedImage[] hurtFrames;

    protected int currentFrame = 0;
    protected float animationCounter = 0;
    protected boolean isAttacking = false;

    protected float attackTimer = 0;
    protected float patrolTimer = 0;
    protected float chaseTimer = 0;
    protected float telegraphTimer = 0;
    protected float hurtTimer = 0;

    public Enemy(float startX, float startY) {
        this.x = startX;
        this.y = startY;
        this.health = getMaxHealth();
        loadSprites();
    }

    public void update(float deltaTime, Player player, CheckCollision collisionChecker, TileManager tileManager) {
        if (currentState == State.DEAD) return;

        stateTimer += deltaTime;
        updateGravity(tileManager);
        updateStateMachine(player);
        handleCollisions(collisionChecker, tileManager);
        handleAttack(player);
        updateAnimation(deltaTime);
        borderHandling(tileManager);
    }

    public void draw(Graphics g) {
        if (currentState == State.DEAD) return;

        Graphics2D g2 = (Graphics2D) g;
        BufferedImage image = getCurrentFrame();
        int visualY = (int) y + getVisualYOffset();
        int drawX = (int) x;

        if (image != null) {
            if (direction == 1) {
                g2.drawImage(image, drawX + getWidth(), visualY, -getWidth(), getHeight(), null);
            } else {
                g2.drawImage(image, drawX, visualY, getWidth(), getHeight(), null);
            }
        } else {
            applyStateVisuals(g);
            g.setFont(new Font("Arial", Font.BOLD, getDebugFontSize()));
            g.drawString(getDebugLabel(), (int) x, visualY - 5);
            g.fillRect((int) x + 10, visualY, getWidth() - 20, getHeight() - 20);
        }

        drawExtraUI(g, visualY);

        if (currentState == State.TELEGRAPH) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, getTelegraphFontSize()));
            FontMetrics fm = g.getFontMetrics();
            int exclamationWidth = fm.stringWidth("!");
            int exclamationX = (int) x + (getWidth() / 2) - (exclamationWidth / 2);
            int exclamationY = visualY + getTelegraphYOffset();
            g.drawString("!", exclamationX, exclamationY);
        }

        renderDebugHitboxes(g);
    }

    protected void drawExtraUI(Graphics g, int visualY) {
    }

    protected int getDebugFontSize() {
        return 12;
    }

    protected int getTelegraphFontSize() {
        return 24;
    }

    protected int getTelegraphYOffset() {
        return 25;
    }

    protected String getDebugLabel() {
        return currentState.name();
    }

    protected void loadSprites() {
        attackFrames = loadFrames(getAttackSpriteFile(), getAttackFrameCount());
        patrolFrames = loadFrames(getPatrolSpriteFile(), getPatrolFrameCount());
        chaseFrames = loadFrames(getChaseSpriteFile(), getChaseFrameCount());
        telegraphFrames = loadFrames(getTelegraphSpriteFile(), getTelegraphFrameCount());
        hurtFrames = loadFrames(getHurtSpriteFile(), getHurtFrameCount());
        debugSpriteStatus();
    }

    protected BufferedImage[] loadFrames(String spriteFile, int frameCount) {
        try {
            BufferedImage sheet = ImageIO.read(new File(spriteFile));
            int frameWidth = sheet.getWidth() / frameCount;
            int frameHeight = sheet.getHeight();
            BufferedImage[] frames = new BufferedImage[frameCount];

            for (int i = 0; i < frameCount; i++) {
                frames[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, frameHeight);
            }

            return frames;
        } catch (Exception e) {
            System.err.println("Failed to load sprite sheet: " + spriteFile);
            System.err.println(e.getMessage());
            return null;
        }
    }

    protected void renderDebugHitboxes(Graphics g) {
        if (!debugMode) return;
        g.setColor(Color.BLUE);
        Rectangle body = getEnemyHitbox();
        g.drawRect(body.x, body.y, body.width, body.height);

        if (currentState == State.ATTACK) {
            g.setColor(Color.RED);
            Rectangle attack = getAttackHitbox();
            g.drawRect(attack.x, attack.y, attack.width, attack.height);
        }
    }

    protected BufferedImage getCurrentFrame() {
        if (isAttacking && attackFrames != null && attackFrames.length > 0) {
            return attackFrames[Math.min(currentFrame, attackFrames.length - 1)];
        } else if (currentState == State.PATROL && patrolFrames != null && patrolFrames.length > 0) {
            return patrolFrames[Math.min(currentFrame, patrolFrames.length - 1)];
        } else if (currentState == State.CHASE && chaseFrames != null && chaseFrames.length > 0) {
            return chaseFrames[Math.min(currentFrame, chaseFrames.length - 1)];
        } else if (currentState == State.TELEGRAPH && telegraphFrames != null && telegraphFrames.length > 0) {
            return telegraphFrames[Math.min(currentFrame, telegraphFrames.length - 1)];
        } else if (currentState == State.HURT && hurtFrames != null && hurtFrames.length > 0) {
            return hurtFrames[Math.min(currentFrame, hurtFrames.length - 1)];
        }
        return null;
    }

    protected void updateAnimation(float deltaTime) {
        if (isAttacking) {
            updateAttackAnimation(deltaTime);
        } else if (currentState == State.PATROL && patrolFrames != null) {
            updateLoopingAnimation(deltaTime, patrolFrames.length, true);
        } else if (currentState == State.CHASE && chaseFrames != null) {
            updateLoopingAnimation(deltaTime, chaseFrames.length, false);
        } else if (currentState == State.TELEGRAPH && telegraphFrames != null) {
            updateTelegraphAnimation(deltaTime);
        } else if (currentState == State.HURT && hurtFrames != null) {
            updateHurtAnimation(deltaTime);
        }
    }

    protected void updateLoopingAnimation(float deltaTime, int length, boolean patrol) {
        if (patrol) {
            patrolTimer += deltaTime;
            if (patrolTimer >= getAnimationSpeed()) {
                currentFrame = (currentFrame + 1) % length;
                patrolTimer = 0;
            }
        } else {
            chaseTimer += deltaTime;
            if (chaseTimer >= getAnimationSpeed()) {
                currentFrame = (currentFrame + 1) % length;
                chaseTimer = 0;
            }
        }
    }

    protected void updateHurtAnimation(float deltaTime) {
        hurtTimer += deltaTime;
        if (hurtTimer >= getAnimationSpeed()) {
            currentFrame = (currentFrame + 1) % hurtFrames.length;
            hurtTimer = 0;
        }
    }

    protected void updateTelegraphAnimation(float deltaTime) {
        telegraphTimer += deltaTime;
        if (telegraphTimer >= getAnimationSpeed()) {
            currentFrame = (currentFrame + 1) % telegraphFrames.length;
            telegraphTimer = 0;
        }
    }

    protected void updateAttackAnimation(float deltaTime) {
        animationCounter += deltaTime;
        if (animationCounter >= getAnimationSpeed()) {
            currentFrame++;
            animationCounter = 0;

            if (currentFrame >= attackFrames.length) {
                endAttack();
            }
        }
    }

    protected void updateGravity(TileManager tileManager) {
        Rectangle hitbox = getEnemyHitbox();
        int centerX = hitbox.x + (hitbox.width / 2);
        int bottomY = hitbox.y + hitbox.height;
        int tileX = centerX / TILE_SIZE;
        int tileYBelow = (bottomY + 1) / TILE_SIZE;

        isOnGround = tileManager.isTileSolid(tileX, tileYBelow);

        if (isOnGround) {
            if (vy > 0) {
                vy = 0;
                y = (tileYBelow * TILE_SIZE) - (getHitboxHeight() + getHitboxYOffset());
            }
        } else {
            vy += getGravity();
            if (vy > getMaxFallSpeed()) vy = getMaxFallSpeed();
        }
    }

    protected void handleCollisions(CheckCollision collisionChecker, TileManager tileManager) {
        float oldX = x;
        x += vx;

        if (collisionChecker.isColliding(this, tileManager)) {
            x = oldX;
            if (currentState == State.PATROL) {
                direction *= -1;
            }
            vx = 0;
        }

        float oldY = y;
        y += vy;

        if (collisionChecker.isColliding(this, tileManager)) {
            y = oldY;
            if (vy > 0) {
                isOnGround = true;
            }
            vy = 0;
        }
    }

    protected void updateStateMachine(Player player) {
        float enemyCenterX = getEnemyHitbox().x + (getEnemyHitbox().width / 2.0f);
        float playerCenterX = player.getHitbox().x + (player.getHitbox().width / 2.0f);
        float distToPlayer = Math.abs(playerCenterX - enemyCenterX);
        boolean sameLevel = Math.abs(player.getY() - y) < TILE_SIZE * getLevelReachMultiplier();

        if (currentState == State.PATROL && distToPlayer < getPatrolRange() && sameLevel) {
            transitionToChase();
        }

        switch (currentState) {
            case PATROL -> handlePatrolState(player);
            case CHASE -> handleChaseState(player);
            case TELEGRAPH -> handleTelegraphState(player);
            case ATTACK -> handleAttackState();
            case HURT -> handleHurtState();
            case DEAD -> {}
        }
    }

    protected void handlePatrolState(Player player) {
        vx = direction * getPatrolSpeed();

        float enemyCenterX = getEnemyHitbox().x + (getEnemyHitbox().width / 2.0f);
        float playerCenterX = player.getHitbox().x + (player.getHitbox().width / 2.0f);
        float distToPlayer = Math.abs(playerCenterX - enemyCenterX);
        boolean sameLevel = Math.abs(player.getY() - y) < TILE_SIZE * getLevelReachMultiplier();

        if (distToPlayer < getPatrolRange() && sameLevel) {
            transitionToChase();
        }
    }

    protected void handleChaseState(Player player) {
        Rectangle enemyHb = getEnemyHitbox();
        Rectangle playerHb = player.getHitbox();

        float enemyCenterX = enemyHb.x + (enemyHb.width / 2.0f);
        float playerCenterX = playerHb.x + (playerHb.width / 2.0f);
        float horizontalDist = Math.abs(playerCenterX - enemyCenterX);

        if (horizontalDist > getChaseDropRange()) {
            currentState = State.PATROL;
            stateTimer = 0;
            return;
        }

        float maxAttackDistance = enemyHb.width + getAttackHitboxWidth() * getAttackDistanceFactor();
        float minAttackDistance = (enemyHb.width / 2.0f) + (playerHb.width / 2.0f);

        if (horizontalDist < minAttackDistance) {
            direction = (horizontalDist < 0.1f) ? 1 : ((playerCenterX > enemyCenterX) ? -1 : 1);
            vx = direction * getChaseSpeed();
        } else if (horizontalDist <= maxAttackDistance) {
            vx = 0;
            direction = (playerCenterX > enemyCenterX) ? 1 : -1;
            transitionToTelegraph();
        } else {
            direction = (playerCenterX > enemyCenterX) ? 1 : -1;
            vx = direction * getChaseSpeed();
        }
    }

    protected void handleTelegraphState(Player player) {
        vx = 0;
        if (stateTimer > getTelegraphTime()) {
            startAttack(player);
        }
    }

    protected void handleAttackState() {
        vx = 0;
    }

    protected void handleHurtState() {
        vx = 0;
        if (stateTimer > getHurtDuration()) {
            if (health <= 0) {
                currentState = State.DEAD;
            } else {
                currentState = State.PATROL;
                currentFrame = 0;
            }
            stateTimer = 0;
        }
    }

    protected void transitionToChase() {
        currentState = State.CHASE;
        stateTimer = 0;
        currentFrame = 0;
    }

    protected void transitionToTelegraph() {
        if (currentState != State.TELEGRAPH) {
            currentState = State.TELEGRAPH;
            stateTimer = 0;
            currentFrame = 0;
            vx = 0;
        }
    }

    protected void startAttack(Player player) {
        currentState = State.ATTACK;
        stateTimer = 0;
        isAttacking = true;
        currentFrame = 0;
        animationCounter = 0;
        attackTimer = 0;

        if (player != null) {
            direction = (player.getX() < x) ? -1 : 1;
        }
    }

    protected void endAttack() {
        isAttacking = false;
        currentState = State.CHASE;
        stateTimer = 0;
        currentFrame = 0;
        attackTimer = 0;
    }

    protected Rectangle getAttackHitbox() {
        int attackX;
        int bodyHitboxX = (int) (x + getHitboxXOffset());
        int attackY = (int) (y + getAttackHitboxYOffset());

        if (direction == 1) {
            attackX = bodyHitboxX + getHitboxWidth() + getAttackHitboxXOffset();
        } else {
            attackX = bodyHitboxX - getAttackHitboxWidth() - getAttackHitboxXOffset();
        }

        return new Rectangle(attackX, attackY, getAttackHitboxWidth(), getAttackHitboxHeight());
    }

    protected void handleAttack(Player player) {
        if (currentState != State.ATTACK || !isAttacking) return;

        attackTimer += 1.0f / FPS;
        if (attackTimer >= getAttackDamageFrame() && attackTimer < getAttackDamageFrame() + 0.1f) {
            performAttack(player);
        }
    }

    protected void performAttack(Player player) {
        if (getAttackHitbox().intersects(player.getHitbox())) {
            player.takeDamage(getDamageAmount());
        }
    }

    public void takeDamage(int damage) {
        if (currentState == State.DEAD || currentState == State.HURT) return;

        health -= damage;
        currentState = State.HURT;
        stateTimer = 0;
        currentFrame = 0;
        vx = -direction * getChaseSpeed() * 1.2f;
        vy = getHurtKnockbackY();
    }

    protected void applyStateVisuals(Graphics g) {
        switch (currentState) {
            case TELEGRAPH -> g.setColor(Color.YELLOW);
            case ATTACK -> g.setColor(Color.ORANGE);
            case HURT -> g.setColor(Color.MAGENTA);
            case DEAD -> g.setColor(Color.GRAY);
            default -> g.setColor(Color.RED);
        }
    }

    public void borderHandling(TileManager tileManager) {
        int mapWidth = tileManager.getTileMap().getMap()[0].length * TILE_SIZE;

        if (x < 0) {
            x = 0;
            direction = 1;
        } else if (x + getWidth() > mapWidth) {
            x = mapWidth - getWidth();
            direction = -1;
        }
    }

    public float distanceTo(Player player) {
        return Math.abs(player.getX() - x);
    }

    public void debugSpriteStatus() {
        System.out.println("=== " + getClass().getSimpleName().toUpperCase() + " SPRITE STATUS ===");
        System.out.println("Attack frames: " + (attackFrames != null ? attackFrames.length : "NULL"));
        System.out.println("Patrol frames: " + (patrolFrames != null ? patrolFrames.length : "NULL"));
        System.out.println("Position: (" + x + ", " + y + ")");
        System.out.println("========================");
    }

    public Rectangle getEnemyHitbox() {
        return new Rectangle(
            (int) (x + getHitboxXOffset()),
            (int) (y + getHitboxYOffset()),
            getHitboxWidth(),
            getHitboxHeight()
        );
    }

    protected int getWidth() { return 128; }
    protected int getHeight() { return 128; }
    protected int getHitboxXOffset() { return 43; }
    protected int getHitboxYOffset() { return 0; }
    protected int getHitboxWidth() { return getWidth() / 3; }
    protected int getHitboxHeight() { return getHeight() / 2; }
    protected int getVisualYOffset() { return -30; }
    protected int getAttackHitboxWidth() { return 28; }
    protected int getAttackHitboxHeight() { return 62; }
    protected int getAttackHitboxXOffset() { return -5; }
    protected int getAttackHitboxYOffset() { return 0; }
    protected int getDamageAmount() { return 35; }
    protected float getPatrolSpeed() { return 0.5f; }
    protected float getChaseSpeed() { return 3.0f; }
    protected float getGravity() { return 0.5f; }
    protected float getMaxFallSpeed() { return 12.0f; }
    protected float getPatrolRange() { return 50.0f; }
    protected float getChaseDropRange() { return 300.0f; }
    protected float getTelegraphTime() { return 0.5f; }
    protected float getAttackDamageFrame() { return 0.1f; }
    protected float getAnimationSpeed() { return 0.08f; }
    protected float getHurtDuration() { return 0.3f; }
    protected float getHurtKnockbackY() { return -5.0f; }
    protected float getAttackDistanceFactor() { return 0.33f; }
    protected int getLevelReachMultiplier() { return 2; }
    protected int getMaxHealth() { return 500; }
    protected String getAttackSpriteFile() { return "Assets/skeletonPack/Attack/Sword/Skeleton_Default_Attack_Sword.png"; }
    protected String getPatrolSpriteFile() { return "Assets/skeletonPack/Walk/Sword/MP_Skeleton_Default_Walk_Sword.png"; }
    protected String getChaseSpriteFile() { return "Assets/skeletonPack/Run/Sword/Skeleton_Default_Run_Sword.png"; }
    protected String getTelegraphSpriteFile() { return "Assets/skeletonPack/Idle/Sword/Skeleton_Default_Idle_Sword.png"; }
    protected String getHurtSpriteFile() { return "Assets/skeletonPack/Hurt/Skeleton_Default_Hurt.png"; }
    protected int getAttackFrameCount() { return 6; }
    protected int getPatrolFrameCount() { return 6; }
    protected int getChaseFrameCount() { return 6; }
    protected int getTelegraphFrameCount() { return 6; }
    protected int getHurtFrameCount() { return 2; }

    public float getX() { return x; }
    public float getY() { return y; }
    public State getCurrentState() { return currentState; }
    public int getHealth() { return health; }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public boolean isDead() {
        return currentState == State.DEAD;
    }

    public void kill() {
        health = 0;
        currentState = State.DEAD;
    }
}
