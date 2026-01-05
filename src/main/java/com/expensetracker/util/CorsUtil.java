package com.expensetracker.util;

import com.expensetracker.config.CorsProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Utility class to provide CORS origins for use in @CrossOrigin annotations
 * Note: @CrossOrigin annotations are optional since global CORS config handles it
 */
@Component
public class CorsUtil {
    
    private static CorsProperties corsProperties;
    
    @Autowired
    public void setCorsProperties(CorsProperties corsProperties) {
        CorsUtil.corsProperties = corsProperties;
    }
    
    public static String[] getAllowedOrigins() {
        if (corsProperties == null) {
            return new String[]{"http://localhost:3000"};
        }
        List<String> origins = corsProperties.getAllowedOrigins();
        return origins.toArray(new String[0]);
    }
}

