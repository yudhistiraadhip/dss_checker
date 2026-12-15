package id.go.bi.helper;

@SuppressWarnings("serial")
public class DSSException extends RuntimeException{
	public DSSException() {
		super();
	}
	
	public DSSException(String message) {
		super(message);
	}
	
	public DSSException(String message, Throwable cause) {
		super(message, cause);
	}
	
	@Override
	public String toString() {
		return this.getMessage();
	}
}
