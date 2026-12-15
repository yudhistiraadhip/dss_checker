package id.go.bi.controller;

import id.go.bi.beanhelper.AuctionWinnerBeanReader;
import id.go.bi.dbhelper.DBQueryHelper;
import id.go.bi.dbhelper.DBSQLFactory;
import id.go.bi.dbhelper.ParameterCouponDao;
import id.go.bi.helper.DSSException;
import id.go.bi.helper.ErrorRequestDispatcher;
import id.go.bi.helper.Parameters;
import id.go.bi.helper.StorageHelper;
import id.go.bi.model.GsoParentAuction;
import id.go.bi.model.ParameterCoupon;
import id.go.bi.model.ResultJoin;
import id.go.bi.pdfhelper.PdfWriterHelper;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.time.LocalDateTime;


/**
 * Servlet implementation class UploadDownloadFileServlet
 */
@WebServlet("/UploadDownloadFileServlet")
@MultipartConfig(
	fileSizeThreshold = 1024 * 1024,  // 1MB
	maxFileSize = 1024 * 1024,       // 10MB
	maxRequestSize = 1024 * 1024	// 1MB
)
public class UploadDownloadFileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private File file;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public UploadDownloadFileServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub

        String auctionCode = "";
        String parentAuctionCode = "";
        boolean isGreenshoe = false;
        
        try{
        	
        	String contentType = request.getContentType();
            if (contentType == null || !contentType.startsWith("multipart/form-data")) {
            	response.getWriter().write("Content Type not valid");
                return;
            }
            
            Part filePart = request.getPart("fileName");
            String submittedName = filePart.getSubmittedFileName();
            
            if (filePart == null || filePart.getSize() == 0 || submittedName == null || submittedName.isEmpty()) {
            	throw new DSSException("File CSV tidak valid");
            }
            
        	auctionCode = request.getParameter("auctionCode").trim();
            parentAuctionCode = request.getParameter("parentAuctionCode").trim();
            
            String gsoParentCheckbox = request.getParameter("gsoParentCheckbox");
            if (gsoParentCheckbox != null) {
            	isGreenshoe = request.getParameter("gsoParentCheckbox").trim().equals("gso");
            }
            String fileName = StorageHelper.getUploadPath() + "/" + submittedName;
            
            filePart.write(fileName);
            file = new File(fileName);
		} catch (DSSException ex) {
			ErrorRequestDispatcher.dispatchError(ex.toString(), getServletContext(), request, response);
            return;
		} catch(Exception ex) {
			 response.getWriter().write("Exception: " + ex.getMessage());
			 ex.printStackTrace();
		}
        
        System.out.println("====================== START OF CALCULATING: "+auctionCode+" ======================");
        System.out.println("ACS: " + auctionCode +" PAC: " + parentAuctionCode +" GSO: "+ isGreenshoe +"--");
        
        ParameterCoupon pc;
        
        try {
        	pc = ParameterCouponDao.getParameterCoupon(auctionCode);
        } catch (Exception ex) {
			ErrorRequestDispatcher.dispatchError("Terjadi kesalahan saat mencari Auction Code", getServletContext(), request, response);
			return;
        }
        
        if(pc == null){
            ErrorRequestDispatcher.dispatchError("Parameter Auction Code "+auctionCode+" tidak ada di dalam DB", getServletContext(), request, response);
            return;
        } else{
        	if(isGreenshoe){
        		if(!GsoParentAuction.isGsoParentAuctionExist(parentAuctionCode)){
        			ErrorRequestDispatcher.dispatchError("Parameter Parent GSO Auction Code "+parentAuctionCode+" tidak ada di dalam DB", getServletContext(), request, response);
        			return;
	        	}
        	}
        }
        
        
        System.out.println("AUCTION CODE: "+auctionCode+" FOUND");
        
        DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
        Date date = new Date();
        String dateStr = dateFormat.format(date);
        //Set new session
        HttpSession session = request.getSession();
        String sessId = session.getId() + "_" + dateStr;
        sessId = sessId.substring(sessId.length()-12);
        session.setAttribute("auctionCode", auctionCode);
        
        DBSQLFactory db = null;
        
        try{
        	
            db = new DBSQLFactory();
            Parameters.auctionCode = auctionCode;
            System.out.println("-----> Set Out Parameters: "+ Parameters.auctionCode);
            System.out.println("-----> Initialize DB For Session ID: "+ sessId);
            db.initializeDb(sessId);
            
            System.out.println("-----> Executing AuctionWinnerBeanReader");
            AuctionWinnerBeanReader awbr = new AuctionWinnerBeanReader();
            System.out.println(file.getAbsolutePath());
            awbr.readAndCalc(file, sessId, auctionCode, parentAuctionCode, pc);
            
            System.out.println("-----> Join Processing");
            ArrayList<ResultJoin> aList = DBQueryHelper.joinTable2(sessId);
            LocalDateTime dt = LocalDateTime.now();
            String fileNames = "result"+dt.toString()+".pdf";
            
            
            System.out.println("-----> PDF Processing");
            String finalFile = fileNames.replace("+", "").replace(":", "_").replace("csv", "pdf");
            
            File pdfFileTarget = new File(StorageHelper.getStorageDirectory(), finalFile);
            
            PdfWriterHelper.generateReport(pdfFileTarget, aList);
            response.sendRedirect(request.getContextPath() + "/down.jsp?fileName=" + finalFile);
            
            db.closeConnection();
            
            System.out.println("====================== END OF CALCULATING: "+auctionCode+" ======================");
            
            
        }catch(Exception ex){
        	ex.printStackTrace();
        	ErrorRequestDispatcher.dispatchError(ex.getMessage(), getServletContext(), request, response);
            return;
        }
        finally{
        	try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
    	}
	}

}
