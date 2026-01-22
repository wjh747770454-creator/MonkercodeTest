package com.analysis.validator;

import com.analysis.dto.DatabaseConnectionDTO;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.stereotype.Component;

@Component
public class SQLValidator {

    public ValidationResult validateSQL(String sql, String dbType) {
        ValidationResult result = new ValidationResult();
        
        if (sql == null || sql.trim().isEmpty()) {
            result.setValid(false);
            result.setMessage("SQL cannot be empty");
            return result;
        }
        
        sql = sql.trim();
        
        try {
            Statement statement = CCJSqlParserUtil.parse(sql);
            
            if (!(statement instanceof Select)) {
                result.setValid(false);
                result.setMessage("Only SELECT queries are allowed for data analysis");
                return result;
            }
            
            String upperSql = sql.toUpperCase();
            if (upperSql.contains("DROP") || upperSql.contains("DELETE") || 
                upperSql.contains("UPDATE") || upperSql.contains("INSERT") ||
                upperSql.contains("ALTER") || upperSql.contains("TRUNCATE") ||
                upperSql.contains("CREATE")) {
                result.setValid(false);
                result.setMessage("Only SELECT queries are allowed");
                return result;
            }
            
            result.setValid(true);
            result.setMessage("SQL syntax is valid");
            
        } catch (JSQLParserException e) {
            result.setValid(false);
            result.setMessage("SQL syntax error: " + e.getMessage());
        }
        
        return result;
    }

    public static class ValidationResult {
        private boolean valid;
        private String message;

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
