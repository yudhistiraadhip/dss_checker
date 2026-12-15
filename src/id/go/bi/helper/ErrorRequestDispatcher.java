package id.go.bi.helper;

import java.io.IOException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ErrorRequestDispatcher {
	public static void dispatchError(String errorMessage, ServletContext servletContext, HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
		request.setAttribute("errMsg",errorMessage);
		RequestDispatcher rd = servletContext.getRequestDispatcher("/err.jsp");
		rd.forward(request, response);
	}
}
