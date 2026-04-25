import java.awt.*;

public class BossEnemy extends Enemy {
    public BossEnemy(float startX, float startY) {
        super(startX, startY);
    }

    @Override
    protected void drawExtraUI(Graphics g, int visualY) {
        int barWidth = 220;
        int barHeight = 10;
        int drawX = (int) x + (getWidth() - barWidth) / 2;
        int drawY = (int) y + getVisualYOffset() - 12;
        int currentWidth = (int) ((health / (double) getMaxHealth()) * barWidth);

        g.setColor(Color.DARK_GRAY);
        g.fillRect(drawX, drawY, barWidth, barHeight);
        g.setColor(new Color(190, 20, 20));
        g.fillRect(drawX, drawY, currentWidth, barHeight);
        g.setColor(Color.WHITE);
        g.drawRect(drawX, drawY, barWidth, barHeight);
    }

    @Override
    protected String getDebugLabel() {
        return "BOSS " + currentState.name();
    }

    @Override
    protected int getDebugFontSize() {
        return 18;
    }

    @Override
    protected int getTelegraphFontSize() {
        return 32;
    }

    @Override
    protected int getTelegraphYOffset() {
        return 20;
    }

    @Override
    protected void applyStateVisuals(Graphics g) {
        switch (currentState) {
            case TELEGRAPH -> g.setColor(Color.YELLOW);
            case ATTACK -> g.setColor(Color.ORANGE);
            case HURT -> g.setColor(Color.MAGENTA);
            case DEAD -> g.setColor(Color.GRAY);
            default -> g.setColor(Color.PINK);
        }
    }

    @Override
    protected int getWidth() {
        return 192;
    }

    @Override
    protected int getHeight() {
        return 192;
    }

    @Override
    protected int getHitboxXOffset() {
        return 52;
    }

    @Override
    protected int getHitboxYOffset() {
        return 36;
    }

    @Override
    protected int getHitboxWidth() {
        return 84;
    }

    @Override
    protected int getHitboxHeight() {
        return 112;
    }

    @Override
    protected int getVisualYOffset() {
        return -64;
    }

    @Override
    protected int getAttackHitboxWidth() {
        return 84;
    }

    @Override
    protected int getAttackHitboxHeight() {
        return 110;
    }

    @Override
    protected int getAttackHitboxXOffset() {
        return 10;
    }

    @Override
    protected int getAttackHitboxYOffset() {
        return 28;
    }

    @Override
    protected int getDamageAmount() {
        return 85;
    }

    @Override
    protected float getPatrolSpeed() {
        return 0.35f;
    }

    @Override
    protected float getChaseSpeed() {
        return 2.1f;
    }

    @Override
    protected float getPatrolRange() {
        return 220.0f;
    }

    @Override
    protected float getChaseDropRange() {
        return 520.0f;
    }

    @Override
    protected float getTelegraphTime() {
        return 0.75f;
    }

    @Override
    protected float getAttackDamageFrame() {
        return 0.30f;
    }

    @Override
    protected float getAnimationSpeed() {
        return 0.09f;
    }

    @Override
    protected float getHurtDuration() {
        return 0.45f;
    }

    @Override
    protected float getHurtKnockbackY() {
        return -3.5f;
    }

    @Override
    protected float getAttackDistanceFactor() {
        return 0.9f;
    }

    @Override
    protected int getLevelReachMultiplier() {
        return 4;
    }

    @Override
    protected int getMaxHealth() {
        return 900;
    }

    @Override
    protected String getAttackSpriteFile() {
        return "Assets/BossPack/Attack 1/Attack.png";
    }

    @Override
    protected String getPatrolSpriteFile() {
        return "Assets/BossPack/Walk/Walk.png";
    }

    @Override
    protected String getChaseSpriteFile() {
        return "Assets/BossPack/Walk/Walk.png";
    }

    @Override
    protected String getTelegraphSpriteFile() {
        return "Assets/BossPack/Idle/Idle.png";
    }

    @Override
    protected String getHurtSpriteFile() {
        return "Assets/BossPack/Hurt/Hurt.png";
    }

    @Override
    protected int getAttackFrameCount() {
        return 16;
    }

    @Override
    protected int getPatrolFrameCount() {
        return 12;
    }

    @Override
    protected int getChaseFrameCount() {
        return 12;
    }

    @Override
    protected int getTelegraphFrameCount() {
        return 10;
    }

    @Override
    protected int getHurtFrameCount() {
        return 3;
    }
}
