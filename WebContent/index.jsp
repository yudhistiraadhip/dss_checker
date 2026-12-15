<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
	<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
	<title>DSS Checker</title>

	<!-- Google Fonts -->
	<link rel="preconnect" href="https://fonts.googleapis.com">
	<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
	<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">

	<!-- External Stylesheets -->
	<link rel="stylesheet" href="css/jquery-ui.css">
	<link rel="stylesheet" href="css/new-style.css">

	<!-- Scripts -->
	<script src="js/jquery-4.0.0.min.js"></script>
	<script src="js/jquery.blockUI.js"></script>
	<script src="js/jquery-ui.js"></script>
	
</head>
<body>

	<div id="layout">
		<div class="card">
			<div class="header">
				<h1>DSS Checker</h1>
				<h2>Decision Support System Processing Tool</h2>
			</div>

			<div class="content">
				<h2 class="content-subhead">Proses File CSV</h2>
				
				<form action="UploadDownloadFileServlet" method="POST" enctype="multipart/form-data" onSubmit="return validateForm();">
					
					<!-- Auction Code Section -->
					<div class="form-group">
						<label for="auctionCodeField" class="form-label">Auction Code</label>
						<input type="text" id="auctionCodeField" name="auctionCode" class="form-input" placeholder="Masukkan Auction Code" />
						
						<label for="isGreenshoe" class="checkbox-label">
							<input id="isGreenshoe" type="checkbox" name="gsoParentCheckbox" value="gso"> Greenshoe Auction
						</label>

						<!-- Conditional Greenshoe Section -->
						<div id="spanGsoAuctCode">
							<label class="form-label" for="parentAuctionCode">GSO Parent Auction Code</label>
							<input type="text" id="parentAuctionCodeField" name="parentAuctionCode" class="form-input" placeholder="Masukkan Parent Code" />
						</div>
					</div>

					<!-- Upload CSV Section -->
					<div class="form-group">
						<label class="form-label">Upload CSV File</label>
						<div class="file-upload-wrapper">
							<input id="uploadFile" class="form-input file-upload-input" placeholder="Belum ada file dipilih" disabled="disabled" />
							<div class="file-upload-btn">
								<span>Pilih File</span>
								<input type="file" id="uploadBtn" name="fileName" accept=".csv" />
							</div>
						</div>
					</div>

					<!-- Submit Button -->
					<input type="submit" value="Proses CSV" class="btn-submit">
				</form>
			</div>
		</div>
	</div>

	<script>
		var isGreenshoe = false;
		
		function validateForm() {
			const $auctionCode = $('#auctionCodeField');
			if (!$auctionCode.val().trim()) {
				alert("Silakan masukkan Auction Code");
				$auctionCode.focus();
				return false;
			}
			
			if (isGreenshoe){
				const $parentAuctionCode = $('#parentAuctionCodeField');
				if (!$parentAuctionCode.val().trim()){
					alert("Silakan masukkan Parent Auction Code");
					$parentAuctionCode.focus();
					return false;
				}
			}

			const fileInput = $('#uploadBtn')[0];
			if (!fileInput.files || fileInput.files.length === 0) {
				alert("Silakan pilih file CSV terlebih dahulu");
				return false;
			}

			return true;
		}
		
		$(document).ready(function() {
			$('#spanGsoAuctCode').hide();
			
			$('#isGreenshoe').change(function(){
				isGreenshoe = this.checked;
				if(this.checked){
					$('#spanGsoAuctCode').slideDown(200);
				} else {
					$('#spanGsoAuctCode').slideUp(200);
				}
			});
			
			$('#uploadBtn').change(function() {
				const fileName = $(this).val().split('\\').pop() || "Belum ada file dipilih";
				$('#uploadFile').val(fileName);
			});
		}); 
	</script>

</body>
</html>