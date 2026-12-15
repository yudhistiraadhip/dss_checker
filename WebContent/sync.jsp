<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
	<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
	<title>Download Report</title>
	<link rel="stylesheet" href="css/pure-min.css">
	<link rel="stylesheet" href="css/side-menu.css">
</head>
<body>
	
	<div id="layout">
	    <div id="main">
	        <div class="header">
	            <h1>DSS Checker</h1>
	            <h2>...</h2>
	        </div>
	
	        <div class="content">
	        	<h2 class="content-subhead">Synchronize DB Parameter</h2>
					<%
						String resultStr = (String)request.getAttribute("res");
						if(!resultStr.equalsIgnoreCase("")){
							
					%>
						<p>Sync DB Berhasil</p>
			            <p>
			            	<input  class="pure-button pure-button-primary" type="submit" value="Back" onclick="window.location='/DSSChecker/Start';" />
			            </p>
		            <%
						}else{
							
					%>
						<p>Sync DB Gagal</p>
			            <p>
			            	<input  class="pure-button pure-button-primary" type="submit" value="Back" onclick="window.location='/DSSChecker/Start';" />
			            </p>
					<%	
						}
		            %>
	        </div>
	    </div>
	</div>
	
	<script src="js/ui.js"></script>

	
</body>
</html>