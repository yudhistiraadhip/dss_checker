package id.go.bi.beanhelper;

import id.go.bi.model.ResultJoin;
import java.nio.charset.StandardCharsets;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.time.LocalDateTime;

import com.univocity.parsers.csv.CsvRoutines;


public class ResultJoinBeanWriter {
	
	public String writeResultJoin(ArrayList<ResultJoin> aList) throws Exception{
        CsvRoutines routines = new CsvRoutines();
        
        LocalDateTime dt = LocalDateTime.now();
        String fileName = "result"+dt.toString()+".csv";
        
        File fout = new File(fileName.replace("+", "").replace(":", "_"));
        
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(fout), StandardCharsets.UTF_8)) {
        	routines.writeAll(aList, ResultJoin.class, writer);
        }
        
        String foutStr = fout.getAbsolutePath();
        return foutStr;
    }
}
