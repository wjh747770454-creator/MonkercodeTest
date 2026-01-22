package com.analysis.controller;

import com.analysis.util.CaptchaUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/captcha")
    public void generateCaptcha(HttpServletResponse response, HttpSession session) throws IOException {
        response.setContentType("image/jpeg");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        CaptchaUtil.CaptchaResult captcha = CaptchaUtil.generateCaptcha();
        session.setAttribute("captcha", captcha.getCode().toUpperCase());

        try (OutputStream out = response.getOutputStream()) {
            ImageIO.write(captcha.getImage(), "jpg", out);
            out.flush();
        }
    }

    @PostMapping("/api/login")
    @ResponseBody
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password,
                                     @RequestParam String captcha,
                                     HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equals(captcha.toUpperCase())) {
            result.put("success", false);
            result.put("message", "验证码错误");
            return result;
        }

        session.removeAttribute("captcha");

        if ("admin".equals(username) && "admin123".equals(password)) {
            session.setAttribute("username", username);
            session.setAttribute("loginTime", System.currentTimeMillis());
            result.put("success", true);
            result.put("message", "登录成功");
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
        }

        return result;
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/")
    public String index(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        return "redirect:/analysis";
    }
}
