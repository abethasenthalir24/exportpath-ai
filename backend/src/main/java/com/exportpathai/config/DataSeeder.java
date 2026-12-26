package com.exportpathai.config;

import com.exportpathai.model.ComplianceRule;
import com.exportpathai.repository.ComplianceRuleRepository;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds demo compliance rules into SQLite on first startup.
 * All rules are educational demo data, not official legal advice.
 */
@Component
public class DataSeeder implements SmartInitializingSingleton {

    public static final String DATA_DISCLAIMER =
            "Demo compliance rules for educational purposes only. Verify official requirements with DGFT, CBIC, and destination-country customs authorities.";

    public static final List<String> SUPPORTED_PRODUCTS = List.of(
            "Cotton Garments",
            "Leather Goods",
            "Spices & Food Products",
            "Handicrafts",
            "Engineering Goods"
    );

    public static final List<String> SUPPORTED_COUNTRIES = List.of(
            "Germany",
            "United States",
            "United Kingdom",
            "UAE",
            "Japan"
    );

    private final ComplianceRuleRepository ruleRepository;

    public DataSeeder(ComplianceRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    @Override
    public void afterSingletonsInstantiated() {
        if (ruleRepository.count() > 0) {
            return;
        }

        List<ComplianceRule> demoRules = List.of(
                // === Category 1: Registration & Identity (Total: 25) ===
                new ComplianceRule(
                        "IEC",
                        "Importer Exporter Code (IEC)",
                        "Registration & Identity",
                        12,
                        "CRITICAL",
                        "ALL",
                        "ALL",
                        "Mandatory 10-digit business identifier issued by DGFT for exporting from India.",
                        "Apply online on the DGFT portal using your PAN, business bank details, and digital signature."
                ),
                new ComplianceRule(
                        "GST_REG",
                        "GST Registration Certificate",
                        "Registration & Identity",
                        8,
                        "HIGH",
                        "ALL",
                        "ALL",
                        "Required for zero-rated export invoicing and claiming input tax credit refunds.",
                        "Complete GST registration on gst.gov.in with business address proof and bank verification."
                ),
                new ComplianceRule(
                        "RCMC",
                        "Registration-Cum-Membership Certificate (RCMC)",
                        "Registration & Identity",
                        5,
                        "MEDIUM",
                        "ALL",
                        "ALL",
                        "Membership with the relevant Export Promotion Council (e.g., AEPC for garments) for incentives.",
                        "Register on the DGFT common digital platform for your sector's Export Promotion Council."
                ),

                // === Category 2: Shipping & Customs (Total: 30) ===
                new ComplianceRule(
                        "COMMERCIAL_INVOICE",
                        "Commercial Invoice",
                        "Shipping & Customs",
                        10,
                        "CRITICAL",
                        "ALL",
                        "ALL",
                        "Core billing document stating buyer, seller, HS codes, quantity, Incoterms, and value.",
                        "Prepare a standardized export invoice template including IEC, GSTIN, Incoterms, and currency."
                ),
                new ComplianceRule(
                        "PACKING_LIST",
                        "Packing List",
                        "Shipping & Customs",
                        8,
                        "HIGH",
                        "ALL",
                        "ALL",
                        "Itemizes carton count, dimensions, net/gross weights, and contents for customs inspection.",
                        "Generate carton-level packing lists matching every line item on your commercial invoice."
                ),
                new ComplianceRule(
                        "CERTIFICATE_OF_ORIGIN",
                        "Certificate of Origin (CoO)",
                        "Shipping & Customs",
                        7,
                        "HIGH",
                        "ALL",
                        "ALL",
                        "Confirms goods were manufactured in India for customs clearance and duty preferences.",
                        "Apply via the DGFT e-CoO portal or an authorized Chamber of Commerce before shipment."
                ),
                new ComplianceRule(
                        "HS_CODE",
                        "Verified HSN / HS Code Classification",
                        "Shipping & Customs",
                        5,
                        "MEDIUM",
                        "ALL",
                        "ALL",
                        "Accurate 6-to-8-digit tariff code used to determine duties, restrictions, and export benefits.",
                        "Confirm the exact 8-digit ITC-HS code with your Customs House Agent (CHA) and buyer."
                ),

                // === Category 3: Quality & Compliance (Total: 25) ===
                new ComplianceRule(
                        "PRODUCT_SAFETY_LABEL",
                        "Product Safety & Labeling Compliance",
                        "Quality & Compliance",
                        15,
                        "CRITICAL",
                        "ALL",
                        "ALL",
                        "Destination-country labeling, fiber/ingredient disclosure, and basic safety documentation.",
                        "Confirm target-market labeling rules with your importer and attach compliant care or safety labels."
                ),
                new ComplianceRule(
                        "QUALITY_INSPECTION",
                        "Pre-Shipment Quality Inspection Certificate",
                        "Quality & Compliance",
                        10,
                        "MEDIUM",
                        "ALL",
                        "ALL",
                        "Independent verification that goods meet buyer specs, reducing rejection and return risks.",
                        "Book a pre-shipment inspection through an accredited agency (e.g., SGS, Intertek, or EIA)."
                ),

                // === Category 4: Banking & Trade Finance (Total: 20) ===
                new ComplianceRule(
                        "AD_CODE",
                        "Authorized Dealer (AD) Code Registration",
                        "Banking & Trade Finance",
                        12,
                        "CRITICAL",
                        "ALL",
                        "ALL",
                        "14-digit bank code registered with ICEGATE customs so export shipping bills can be filed.",
                        "Obtain the AD Code letter from your business bank's forex branch and register it on ICEGATE."
                ),
                new ComplianceRule(
                        "LUT",
                        "GST Letter of Undertaking (LUT)",
                        "Banking & Trade Finance",
                        8,
                        "HIGH",
                        "ALL",
                        "ALL",
                        "Lets eligible exporters ship without paying upfront IGST, protecting working capital.",
                        "File Form GST RFD-11 online via gst.gov.in before dispatching your first export shipment."
                ),

                // === Tailored Demo Overrides (specific product / country) ===
                new ComplianceRule(
                        "PRODUCT_SAFETY_LABEL",
                        "EU Textile Labeling & REACH Declaration",
                        "Quality & Compliance",
                        15,
                        "CRITICAL",
                        "Cotton Garments",
                        "Germany",
                        "EU rules require fiber composition labels in German/EU format and REACH chemical compliance.",
                        "Verify German/EU fiber & care labels, collect dye-house REACH compliance certificates, or obtain OEKO-TEX testing."
                ),
                new ComplianceRule(
                        "PRODUCT_SAFETY_LABEL",
                        "US Textile Fiber & FTC Care Labeling",
                        "Quality & Compliance",
                        15,
                        "CRITICAL",
                        "Cotton Garments",
                        "United States",
                        "US imports require country-of-origin, fiber percentage, and permanent FTC care labels.",
                        "Review FTC garment labeling rules and ensure every sewn-in label lists fiber content and 'Made in India'."
                ),
                new ComplianceRule(
                        "PRODUCT_SAFETY_LABEL",
                        "FSSAI Export & Destination Food Safety Certificate",
                        "Quality & Compliance",
                        15,
                        "CRITICAL",
                        "Spices & Food Products",
                        "ALL",
                        "Food and spice shipments require hygiene, residue testing, and destination food-safety paperwork.",
                        "Obtain lab test reports (pesticide/aflatoxin) and check Spices Board / FSSAI export certification needs."
                ),
                new ComplianceRule(
                        "PRODUCT_SAFETY_LABEL",
                        "REACH & Leather Chemical Compliance Report",
                        "Quality & Compliance",
                        15,
                        "CRITICAL",
                        "Leather Goods",
                        "Germany",
                        "German/EU buyers check restricted substances (e.g., chromium VI) on finished leather goods.",
                        "Request a lab test report from an accredited facility confirming EU chemical safety limits."
                )
        );

        ruleRepository.saveAll(demoRules);
    }
}
