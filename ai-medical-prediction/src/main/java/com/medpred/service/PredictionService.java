package com.medpred.service;

import com.medpred.model.Patient;

public class PredictionService {

    // Normal ranges
    private static final double NORMAL_BMI_MIN = 18.5;
    private static final double NORMAL_BMI_MAX = 24.9;
    private static final double NORMAL_BP_MIN = 80;
    private static final double NORMAL_BP_MAX = 120;
    private static final double NORMAL_GLUCOSE_MAX = 120;
    private static final double NORMAL_AGE_RISK_START = 45; // Age when risk starts increasing

    public double predictRisk(Patient p) {
        double riskScore = 0.0;
        
        // 1. BMI Risk (weight: 25%)
        double bmiRisk = calculateBMIRisk(p.getBmi());
        riskScore += bmiRisk * 0.25;
        
        // 2. Blood Pressure Risk (weight: 30%)
        double bpRisk = calculateBPRisk(p.getBloodPressure());
        riskScore += bpRisk * 0.30;
        
        // 3. Glucose Risk (weight: 30%)
        double glucoseRisk = calculateGlucoseRisk(p.getGlucose());
        riskScore += glucoseRisk * 0.30;
        
        // 4. Age Risk (weight: 10%)
        double ageRisk = calculateAgeRisk(p.getAge());
        riskScore += ageRisk * 0.10;
        
        // 5. Sex factor (slight adjustment: 5%)
        double sexRisk = "F".equalsIgnoreCase(p.getSex()) ? 0.03 : 0.02;
        riskScore += sexRisk;
        
        // Ensure result is between 0 and 1
        return Math.min(1.0, Math.max(0.0, riskScore));
    }
    
    private double calculateBMIRisk(double bmi) {
        if (bmi >= NORMAL_BMI_MIN && bmi <= NORMAL_BMI_MAX) {
            return 0.0; // Normal BMI, no risk
        } else if (bmi < NORMAL_BMI_MIN) {
            // Underweight: risk increases as BMI decreases
            double deviation = NORMAL_BMI_MIN - bmi;
            return Math.min(1.0, deviation / 10.0); // Max risk at BMI < 8.5
        } else {
            // Overweight/Obese: risk increases as BMI increases
            double deviation = bmi - NORMAL_BMI_MAX;
            if (bmi < 30) {
                return Math.min(0.5, deviation / 10.0); // Overweight: up to 50% risk
            } else {
                return Math.min(1.0, 0.5 + (bmi - 30) / 20.0); // Obese: up to 100% risk
            }
        }
    }
    
    private double calculateBPRisk(double bp) {
        if (bp >= NORMAL_BP_MIN && bp <= NORMAL_BP_MAX) {
            return 0.0; // Normal BP, no risk
        } else if (bp < NORMAL_BP_MIN) {
            // Low BP (hypotension)
            double deviation = NORMAL_BP_MIN - bp;
            return Math.min(1.0, deviation / 40.0); // Max risk at BP < 40
        } else {
            // High BP (hypertension)
            double deviation = bp - NORMAL_BP_MAX;
            if (bp < 140) {
                return Math.min(0.5, deviation / 40.0); // Elevated: up to 50% risk
            } else if (bp < 180) {
                return Math.min(0.8, 0.5 + (bp - 140) / 100.0); // Stage 1-2: up to 80% risk
            } else {
                return 1.0; // Crisis: 100% risk
            }
        }
    }
    
    private double calculateGlucoseRisk(double glucose) {
        if (glucose <= NORMAL_GLUCOSE_MAX) {
            // Normal or low glucose
            if (glucose < 70) {
                // Hypoglycemia
                double deviation = 70 - glucose;
                return Math.min(1.0, deviation / 40.0); // Max risk at glucose < 30
            }
            return 0.0; // Normal glucose
        } else {
            // High glucose (hyperglycemia/diabetes)
            double deviation = glucose - NORMAL_GLUCOSE_MAX;
            if (glucose < 140) {
                return Math.min(0.4, deviation / 50.0); // Prediabetes: up to 40% risk
            } else if (glucose < 200) {
                return Math.min(0.7, 0.4 + (glucose - 140) / 150.0); // Diabetes: up to 70% risk
            } else {
                return 1.0; // Severe diabetes: 100% risk
            }
        }
    }
    
    private double calculateAgeRisk(double age) {
        if (age < NORMAL_AGE_RISK_START) {
            return 0.0; // Low risk for younger patients
        } else {
            // Risk increases gradually with age
            return Math.min(0.5, (age - NORMAL_AGE_RISK_START) / 70.0);
        }
    }
    
    // Generate prescription/recommendations for high-risk patients
    public String generatePrescription(Patient p) {
        StringBuilder prescription = new StringBuilder();
        prescription.append("=== MEDICAL PRESCRIPTION ===\n\n");
        prescription.append("Patient: ").append(p.getName()).append("\n");
        prescription.append("Date: ").append(java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        )).append("\n\n");
        
        prescription.append("CURRENT HEALTH METRICS:\n");
        prescription.append(String.format("- Age: %d years\n", p.getAge()));
        prescription.append(String.format("- Sex: %s\n", p.getSex()));
        prescription.append(String.format("- BMI: %.1f\n", p.getBmi()));
        prescription.append(String.format("- Blood Pressure: %.1f mmHg\n", p.getBloodPressure()));
        prescription.append(String.format("- Glucose Level: %.1f mg/dL\n\n", p.getGlucose()));
        
        prescription.append("RISK ASSESSMENT:\n");
        prescription.append(String.format("Overall Risk: %.1f%% (HIGH RISK)\n\n", p.getLastRisk() * 100));
        
        prescription.append("IDENTIFIED CONCERNS:\n");
        boolean hasConcerns = false;
        
        // BMI concerns
        if (p.getBmi() < NORMAL_BMI_MIN) {
            prescription.append(String.format("⚠ Underweight (BMI %.1f, Normal: 18.5-24.9)\n", p.getBmi()));
            prescription.append("  → Recommendation: Increase caloric intake, consult nutritionist\n");
            hasConcerns = true;
        } else if (p.getBmi() > NORMAL_BMI_MAX) {
            if (p.getBmi() < 30) {
                prescription.append(String.format("⚠ Overweight (BMI %.1f, Normal: 18.5-24.9)\n", p.getBmi()));
            } else {
                prescription.append(String.format("⚠ Obese (BMI %.1f, Normal: 18.5-24.9)\n", p.getBmi()));
            }
            prescription.append("  → Recommendation: Weight management program, diet modification, exercise\n");
            hasConcerns = true;
        }
        
        // Blood Pressure concerns
        if (p.getBloodPressure() < NORMAL_BP_MIN) {
            prescription.append(String.format("⚠ Low Blood Pressure/Hypotension (%.1f mmHg, Normal: 80-120 mmHg)\n", p.getBloodPressure()));
            prescription.append("  → Recommendation: Increase fluid intake, add salt to diet, monitor for dizziness\n");
            hasConcerns = true;
        } else if (p.getBloodPressure() > NORMAL_BP_MAX) {
            if (p.getBloodPressure() < 140) {
                prescription.append(String.format("⚠ Elevated Blood Pressure (%.1f mmHg, Normal: 80-120 mmHg)\n", p.getBloodPressure()));
            } else if (p.getBloodPressure() < 180) {
                prescription.append(String.format("⚠ Hypertension Stage 1-2 (%.1f mmHg, Normal: 80-120 mmHg)\n", p.getBloodPressure()));
            } else {
                prescription.append(String.format("🚨 HYPERTENSIVE CRISIS (%.1f mmHg, Normal: 80-120 mmHg)\n", p.getBloodPressure()));
            }
            prescription.append("  → Recommendation: Antihypertensive medication, reduce sodium, stress management\n");
            hasConcerns = true;
        }
        
        // Glucose concerns
        if (p.getGlucose() < 70) {
            prescription.append(String.format("⚠ Low Blood Sugar/Hypoglycemia (%.1f mg/dL, Normal: <120 mg/dL)\n", p.getGlucose()));
            prescription.append("  → Recommendation: Consume fast-acting carbohydrates, monitor closely\n");
            hasConcerns = true;
        } else if (p.getGlucose() > NORMAL_GLUCOSE_MAX) {
            if (p.getGlucose() < 140) {
                prescription.append(String.format("⚠ Prediabetes (%.1f mg/dL, Normal: <120 mg/dL)\n", p.getGlucose()));
                prescription.append("  → Recommendation: Lifestyle modification, reduce sugar intake\n");
            } else if (p.getGlucose() < 200) {
                prescription.append(String.format("⚠ Diabetes (%.1f mg/dL, Normal: <120 mg/dL)\n", p.getGlucose()));
                prescription.append("  → Recommendation: Diabetic medication, regular monitoring, diet control\n");
            } else {
                prescription.append(String.format("🚨 SEVERE HYPERGLYCEMIA (%.1f mg/dL, Normal: <120 mg/dL)\n", p.getGlucose()));
                prescription.append("  → Recommendation: IMMEDIATE medical attention, insulin therapy\n");
            }
            hasConcerns = true;
        }
        
        if (!hasConcerns) {
            prescription.append("No specific concerns identified.\n");
        }
        
        prescription.append("\n");
        prescription.append("GENERAL RECOMMENDATIONS:\n");
        prescription.append("1. Schedule follow-up appointment within 1-2 weeks\n");
        prescription.append("2. Regular monitoring of vital signs\n");
        prescription.append("3. Maintain medication compliance\n");
        prescription.append("4. Adopt healthy lifestyle: balanced diet, regular exercise, adequate sleep\n");
        prescription.append("5. Avoid smoking and limit alcohol consumption\n\n");
        
        prescription.append("URGENT: Please consult with a healthcare provider immediately.\n");
        prescription.append("This is a computer-generated assessment and requires professional medical evaluation.\n");
        
        return prescription.toString();
    }
}
