package id.go.bi.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import id.go.bi.helper.StorageHelper;

@WebServlet("/viewPdf")
public class ViewPdfServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        // 1. Get and sanitize parameters
        String fileName = request.getParameter("fileName");
        String mode = request.getParameter("mode"); // "view" or "download"

        if (fileName == null || fileName.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing fileName.");
            return;
        }

        // Prevent path traversal security vulnerability
        fileName = new File(fileName).getName();

        // 2. Locate PDF in Tomcat's temp directory
        File pdfFile = new File(StorageHelper.getStorageDirectory(), fileName);
        if (!pdfFile.exists() || !pdfFile.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Requested PDF not found.");
            return;
        }

        // 3. Configure HTTP headers
        response.setContentType("application/pdf");
        response.setContentLengthLong(pdfFile.length());

        String encodedName = URLEncoder.encode(pdfFile.getName(), StandardCharsets.UTF_8).replace("+", "%20");
        String dispositionType = "view".equalsIgnoreCase(mode) ? "inline" : "attachment";
        
        response.setHeader("Content-Disposition", 
                dispositionType + "; filename=\"" + encodedName + "\"; filename*=UTF-8''" + encodedName);

        // 4. Stream bytes to client
        try (FileInputStream in = new FileInputStream(pdfFile);
             OutputStream out = response.getOutputStream()) {

            in.transferTo(out);
            out.flush();
        }
    }
}