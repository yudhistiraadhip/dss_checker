<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
	<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
	<title>DSS Checker</title>
	<link rel="stylesheet" href="css/pure-min.css">
	<link rel="stylesheet" href="css/side-menu.css">
	<link rel="stylesheet" href="css/jquery-ui.css">
	<script src="js/jquery-4.0.0.js"></script>
	<script src="js/jquery.blockUI.js"></script>
	<script src="js/jquery-ui.js"></script>
</head>
<body>

	<div id="layout">
	    <div id="main">
	        <div class="header">
	            <h1>DSS Checker</h1>
	            <h2>...</h2>
	        </div>
	
	        <div class="content">
	            <h2 class="content-subhead">Proses File CSV</h2>
	            <form action="UploadDownloadFileServlet" method="POST" class="pure-form" enctype="multipart/form-data" onSubmit="return validateForm();">
		            <span>Auction Code:</span>
		            <br>
	            	<input type="text" id="auctionCodeField" name="auctionCode" />
	            	<label for="isGreenshoe">
			            <input id="isGreenshoe" type="checkbox" name="gsoParentCheckbox" value="gso"> Greenshoe Auction
			        </label>
			        <br>
			        
			        <!--Settlement Date: </br><input id="datePicker" type="text" />   -->
			        
			        <div id="spanGsoAuctCode">
			        	<br>
			        	<span>GSO Parent Auction Code:</span>
			        	<br>
			        	<input type="text" name="parentAuctionCode" />
			        </div>
		            <!--<p><input type="file" name="fileName"></p>-->
		            <br>
		            <span>Upload CSV</span>
		            <br>
		            <div class="fileUpload pure-button">
		            	<input id="uploadFile" placeholder="Choose File" disabled="disabled" />
						
						<input type="file" class="upload" id="uploadBtn" name="fileName" />
					</div>
					<br><br>
					<input type="submit" value="Proses" class="pure-button pure-button-primary">
	            </form>
	            
	            <!--<h2 class="content-subhead">Synchronize Database Parameter</h2>
	            <p>
	               	<form action="SyncDatabaseServlet" method="POST">
						<input type="submit" value="Sync Database" class="pure-button pure-button-primary" id="btnSync"/>
					</form>
	            </p>
	            -->
	            
	        </div>
	    </div>
	</div>
	
	<script src="js/ui.js"></script>
	
	<script>
		document.getElementById("uploadBtn").onchange = function () {
			document.getElementById("uploadFile").value = this.value;
		}
	</script>
	
	<script>
		$(document).ready(function() {
		    
		    // Initialize datepicker (if datePicker input is uncommented later)
		    if ($('#datePicker').length) {
		        $('#datePicker').datepicker({ dateFormat: 'dd/mm/yy', changeMonth: true, changeYear: true });
		        $('#datePicker').datepicker('option', 'showAnim', 'clip');
		    }
		    
		    $('#btnSync').click(function() { 
		        $.blockUI({ 
		            css: { 
		                border: 'none', 
		                padding: '15px', 
		                backgroundColor: '#000', 
		                '-webkit-border-radius': '10px', 
		                '-moz-border-radius': '10px', 
		                opacity: .5, 
		                color: '#fff' 
		            } 
		        }); 
		    }); 
		    
		    // Bind change event and trigger immediately on page load
		    $('#isGreenshoe').on('change', function() {
		        $('#spanGsoAuctCode').toggle($(this).is(':checked'));
		    }).trigger('change');
	
		});
	</script>
	
	<script>
		function validateForm() {
			const auctionCode = document.getElementById('auctionCodeField');
			if (!auctionCode.value.trim()){
				alert("Silakan masukkan Auction Code");
		        return false; // Prevent form submission
			}
			
		    const fileInput = document.getElementById('uploadBtn');
		    
		    // Check if files.length is greater than 0
		    if (!fileInput.files || fileInput.files.length === 0) {
		        alert("Silakan pilih file CSV terlebih dahulu");
		        return false; // Prevent form submission
		    }
		    
		    const selectedFile = fileInput.files[0];
		    console.log("Selected file:", selectedFile.name);
		    return true; // Proceed with submission
		}
	</script>

</body>
</html>