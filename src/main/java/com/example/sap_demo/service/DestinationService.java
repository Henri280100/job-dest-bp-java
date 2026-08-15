package com.example.sap_demo.service;

import com.sap.cloud.sdk.cloudplatform.connectivity.ApacheHttpClient5Accessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * DestinationService
 */
@Service
public class DestinationService {
    private static final Logger log = LoggerFactory.getLogger(DestinationService.class);

    /**
     * Only inspects the destination configuration, does not call the destination.
     * (no backend call)
     * Useful to check if the destination S4HANA is found and what URL it has.
     * 
     * @param destinationName
     * @return Map with destination info or error message
     */
    public Map<String, Object> inspectDestination(String destinationName) {
        Map<String, Object> result = new HashMap<>();
        result.put("destinationName", destinationName);

        try {
            var destination = DestinationAccessor.getDestination(destinationName).asHttp();
            result.put("url", destination.getUri().toString());
            result.put("proxyType", String.valueOf(destination.get("ProxyType").getOrElse("Internet")));
            result.put("authentication", String.valueOf(destination.get("Authentication").getOrElse("NoAuth")));
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * Call a path on the destination (generic HTTP GET).
     * Example path: /sap/opu/odata/sap/API_BUSINESS_PARTNER/$metadata
     */
    public Map<String, Object> callDestination(String destinationName, String path) {
        Map<String, Object> result = new HashMap<>();
        result.put("destinationName", destinationName);
        result.put("path", path);

        try {
            var httpDestination = DestinationAccessor
                    .getDestination(destinationName)
                    .asHttp();

            var httpClient = ApacheHttpClient5Accessor.getHttpClient(httpDestination);

            String baseUrl = httpDestination.getUri().toString();
            if (baseUrl.endsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            String fullUrl = baseUrl + (path.startsWith("/") ? path : "/" + path);

            var request = new HttpGet(fullUrl);

            // Classic execute style (works with Apache HttpClient 5)
            httpClient.execute(request, response -> {
                int status = response.getCode();
                String body = "";
                if (response.getEntity() != null) {
                    body = EntityUtils.toString(response.getEntity());
                }

                result.put("statusCode", status);
                result.put("success", status >= 200 && status < 300);
                result.put("responseBody",
                        body.length() > 2000 ? body.substring(0, 2000) + "..." : body);

                return null;
            });

        } catch (Exception e) {
            log.error("Failed to call destination '{}': {}", destinationName, e.getMessage(), e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }
}