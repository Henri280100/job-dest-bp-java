package com.example.sap_demo.service;

import java.util.List;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Service;

import com.example.sap_demo.namespaces.businesspartner.BusinessPartner;
import com.example.sap_demo.services.DefaultBUSINESSPARTNERService;
import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpDestination;

@Service
public class BusinessPartnerService {

        private final DefaultBUSINESSPARTNERService service = new DefaultBUSINESSPARTNERService();

        /**
         * Flow:
         * 1. DestinationAccessor asks Destination Service for config
         * 2. Cloud SDK creates HTTP client (with auth headers if needed)
         * 3. Generated VDM client calls OData API
         * 4. Returns Business Partner list
         */
        public List<BusinessPartner> getTop(@Nonnull String destinationName, int top) {
                HttpDestination destination = DestinationAccessor
                                .getDestination(destinationName)
                                .asHttp();

                return service.getAllBusinessPartner()
                                .select(
                                                BusinessPartner.BUSINESS_PARTNER,
                                                BusinessPartner.FIRST_NAME,
                                                BusinessPartner.LAST_NAME)
                                .top(top).executeRequest(destination);
        }
}