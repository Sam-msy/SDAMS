/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.gui.manager.LogicCode;

import Repo.*;
import Service.*;

/**
 *
 * @author Bob Lau
 */
public class ManagerControl {
    private StaffRepo staffRepository;
    private PaymentdRepo paymentRepository;

    private StaffService staffManagementService;
    private StaffReport staffReportService;
    private RevenueReportService revenueReportService;

    public ManagerControl(String staffFile,String paymentFile) {

        staffRepository = new StaffRepo(staffFile);

        paymentRepository = new PaymentdRepo(paymentFile);

        staffManagementService = new StaffService(staffRepository);

        staffReportService = new StaffReport(staffRepository);

        revenueReportService = new RevenueReportService(paymentRepository);
    }

    public StaffService getStaffManagementService() {
        return staffManagementService;
    }

    public StaffReport getStaffReportService() {
        return staffReportService;
    }

    public RevenueReportService getRevenueReportService() {
        return revenueReportService;
    }
}
