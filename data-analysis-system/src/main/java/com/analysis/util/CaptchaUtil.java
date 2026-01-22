package com.analysis.util;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class CaptchaUtil {
    
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    
    public static class CaptchaResult {
        private String code;
        private BufferedImage image;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public BufferedImage getImage() {
            return image;
        }

        public void setImage(BufferedImage image) {
            this.image = image;
        }
    }

    public static CaptchaResult generateCaptcha() {
        CaptchaResult result = new CaptchaResult();
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        
        Random random = new Random();
        
        g.setColor(new Color(248, 248, 255));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            String charStr = CHARS.charAt(random.nextInt(CHARS.length())) + "";
            code.append(charStr);
            
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 24));
            g.drawString(charStr, 20 + i * 25, 30);
        }
        
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            int x1 = random.nextInt(WIDTH);
            int y1 = random.nextInt(HEIGHT);
            int x2 = random.nextInt(WIDTH);
            int y2 = random.nextInt(HEIGHT);
            g.drawLine(x1, y1, x2, y2);
        }
        
        g.dispose();
        
        result.setCode(code.toString());
        result.setImage(image);
        
        return result;
    }
}
