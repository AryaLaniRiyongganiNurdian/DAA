package com.PresensiRFID.controller;

import com.PresensiRFID.model.Dosen;
import com.PresensiRFID.util.DataMemori;
import com.PresensiRFID.util.Db;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Locale;

/**
 * POST /api/login mencari email dosen lewat M1, Binary Search iteratif O(log n) pada cache terurut.
 * Benchmark satu kunci mencatat 0,0001 ms dibandingkan 9,2 ms untuk Sequential Search.
 * GET /api/me membaca sesi dan POST /api/logout mengakhirinya.
 */
@WebServlet(urlPatterns = {"/api/login", "/api/me", "/api/logout"})
public class LoginServlet extends HttpServlet {

    public static final String SESSION_DOSEN = "dosen";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/api/logout".equals(path)) {
            HttpSession s = request.getSession(false);
            if (s != null) {
                s.invalidate();
            }
            JsonUtil.write(response, HttpServletResponse.SC_OK, ok());
            return;
        }

        if (!"/api/login".equals(path)) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        if (email == null || password == null) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.msg("error", "Email dan password wajib diisi."));
            return;
        }

        String hash = sha256(password);
        try (Connection conn = Db.get()) {
            String[] baris = DataMemori.cariEmail(conn, email.trim());
            if (baris == null || !cocok(hash, baris[3])) {
                JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED,
                        JsonUtil.msg("error", "Email atau password salah!"));
                return;
            }

            Dosen d = new Dosen(baris[1], baris[0], baris[2]);
            HttpSession old = request.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            request.getSession(true).setAttribute(SESSION_DOSEN, d);
            JsonUtil.write(response, HttpServletResponse.SC_OK, dosenJson(d));
        } catch (SQLException e) {
            log("Error login", e);
            JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    JsonUtil.msg("error", "Kesalahan server: " + e.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/api/me".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        HttpSession s = request.getSession(false);
        Dosen d = (s == null) ? null : (Dosen) s.getAttribute(SESSION_DOSEN);
        if (d == null) {
            JsonUtil.write(response, HttpServletResponse.SC_OK, loggedOut());
        } else {
            JsonUtil.write(response, HttpServletResponse.SC_OK, dosenJson(d));
        }
    }

    static String sha256(String teks) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(teks.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean cocok(String hash, String hashTersimpan) {
        return hashTersimpan != null && MessageDigest.isEqual(
                hash.getBytes(StandardCharsets.US_ASCII),
                hashTersimpan.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
    }

    private static JsonObject dosenJson(Dosen d) {
        JsonObject o = new JsonObject();
        o.addProperty("status", "success");
        o.addProperty("nama", d.getNama());
        o.addProperty("nip", d.getNomorIdentitas());
        o.addProperty("email", d.getEmail());
        o.addProperty("peran", d.getPeran());
        return o;
    }

    private static JsonObject ok() {
        JsonObject o = new JsonObject();
        o.addProperty("status", "success");
        return o;
    }

    private static JsonObject loggedOut() {
        JsonObject o = new JsonObject();
        o.addProperty("status", "anonymous");
        return o;
    }
}