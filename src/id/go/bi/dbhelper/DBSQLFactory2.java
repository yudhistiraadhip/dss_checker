package id.go.bi.dbhelper;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class DBSQLFactory2 {
private Connection connection;
    
    public DBSQLFactory2() throws SQLException{
    	try{
			Context ctx = new InitialContext();
			DataSource ds = (DataSource)ctx.lookup("java:comp/env/jdbc/hartis");
			connection = ds.getConnection();
		}
		catch (NamingException ex){
			connection = null;
		}
    }

    public Connection getConnection() {
        return connection;
    }
    
    public void closeConnection() throws SQLException{
        connection.close();
    }
}
