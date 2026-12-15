package id.go.bi.dbhelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.GenerousBeanProcessor;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;

import id.go.bi.model.AuctionWinner;

public class AuctionWinnerDao {
    private final BeanListHandler<AuctionWinner> rowHandler = new BeanListHandler<>(AuctionWinner.class, new BasicRowProcessor(new GenerousBeanProcessor()));
    
    public List<AuctionWinner> getAuctionWinners(Connection conn, String sessId, String sql) throws SQLException {
        QueryRunner run = new QueryRunner();

        return run.query(conn, sql, rowHandler);
    }
}
