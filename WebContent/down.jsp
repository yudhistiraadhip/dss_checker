<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String fileName = request.getParameter("fileName");
    if (fileName != null && !fileName.trim().isEmpty()) {
        fileName = new java.io.File(fileName).getName();
    } else {
        fileName = "Unknown_Report.pdf";
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Report Preview - DSS Checker</title>
    <link rel="stylesheet" href="css/new-download.css">
</head>
<body>

    <div class="container">
        <div class="card">
            <!-- Header & Action Toolbar -->
            <div class="header-section">
                <div class="title-group">
                    <h2>Report Berhasil Dibuat</h2>
                    <span class="file-badge">
                        <svg viewBox="0 0 24 24"><path d="M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z"/></svg>
                        <%= fileName %>
                    </span>
                </div>

                <div class="btn-group">
                    <!-- Back Button -->
                    <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-back">
                        <svg viewBox="0 0 24 24"><path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/></svg>
                        Back
                    </a>

                    <!-- View in New Tab Button -->
                    <a href="${pageContext.request.contextPath}/viewPdf?fileName=<%= fileName %>&mode=view" 
                       target="_blank" 
                       class="btn btn-view">
                        <svg viewBox="0 0 24 24"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/></svg>
                        Lihat Fullscreen
                    </a>

                    <!-- Download Button -->
                    <a href="${pageContext.request.contextPath}/viewPdf?fileName=<%= fileName %>&mode=download" 
                       class="btn btn-download">
                        <svg viewBox="0 0 24 24"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
                        Download PDF
                    </a>
                </div>
            </div>

            <!-- Embedded Document Preview Area -->
            <div class="preview-section">
                <div class="preview-header">
                    <h3>Preview Report</h3>
                </div>
                <div class="iframe-wrapper">
                    <iframe src="${pageContext.request.contextPath}/viewPdf?fileName=<%= fileName %>&mode=view"></iframe>
                </div>
            </div>
        </div>
    </div>

</body>
</html>