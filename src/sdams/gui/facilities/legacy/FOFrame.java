
//package facilitiesofficer;
package sdams.gui.facilities.legacy;

public class FOFrame extends javax.swing.JFrame {

    public FOFrame() {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnEIM = new javax.swing.JButton();
        btnFPM = new javax.swing.JButton();
        btnEIS = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Facilities Officer");

        btnBack.setText("Back");
        btnBack.addActionListener(this::btnBackActionPerformed);

        btnEIM.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnEIM.setText("Equipment Inventory Management ");
        btnEIM.addActionListener(this::btnEIMActionPerformed);

        btnFPM.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnFPM.setText("Facility Problem Management");
        btnFPM.addActionListener(this::btnFPMActionPerformed);

        btnEIS.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnEIS.setText("Equipment Inventory Stock Reports");
        btnEIS.addActionListener(this::btnEISActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btnBack)
                .addGap(64, 64, 64)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(66, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnEIM, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 562, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFPM, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 562, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEIS, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 562, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(66, 66, 66))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack))
                .addGap(18, 18, 18)
                .addComponent(btnEIM, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnFPM, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnEIS, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(155, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        dispose();
        gui.facilities.FacilitiesLauncherPage.returnToShell();
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnEIMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEIMActionPerformed
        EIMFrame eim = new EIMFrame();
        eim.setVisible(true);

        this.dispose();
    }//GEN-LAST:event_btnEIMActionPerformed

    private void btnFPMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFPMActionPerformed
        FPMFrame fpm = new FPMFrame();
        fpm.setVisible(true);

        this.dispose();
    }//GEN-LAST:event_btnFPMActionPerformed

    private void btnEISActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEISActionPerformed
        EISFrame eis = new EISFrame();
        eis.setVisible(true);

        this.dispose();
    }//GEN-LAST:event_btnEISActionPerformed

//    public static void main(String args[]) {
//        java.awt.EventQueue.invokeLater(() -> new FOFrame().setVisible(true));
//    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnEIM;
    private javax.swing.JButton btnEIS;
    private javax.swing.JButton btnFPM;
    private javax.swing.JLabel jLabel1;
    // End of variables declaration//GEN-END:variables
}
