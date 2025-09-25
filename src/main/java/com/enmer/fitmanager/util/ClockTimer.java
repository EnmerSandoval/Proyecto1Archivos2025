/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.util;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.Timer;

/**
 *
 * @author Admin
 */
public class ClockTimer extends JLabel{
    private final Timer timer;
    private String pattern = "EEEE, dd MMM yyyy  HH:mm:ss"; 
    private Locale locale = Locale.getDefault();
    private ZoneId zoneId = ZoneId.systemDefault();
    private boolean autoStart = true;

    public ClockTimer() {
        setHorizontalAlignment(RIGHT);
        setText("—"); 
        timer = new Timer(1000, e -> updateClock());
        timer.setInitialDelay(0);
        updateClock();
        timer.start();
    }

    private void updateClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(pattern, locale).withZone(zoneId);
        setText(ZonedDateTime.now(zoneId).format(fmt));
    }

    @Override public void addNotify() { super.addNotify(); if (autoStart) timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    public String getPattern() { return pattern; }
    public void setPattern(String pattern) { this.pattern = pattern; updateClock(); }

    public Locale getLocaleProp() { return locale; }
    public void setLocaleProp(Locale locale) { this.locale = locale != null ? locale : Locale.getDefault(); updateClock(); }

    public String getZoneId() { return zoneId.getId(); }
    public void setZoneId(String zoneIdStr) {
        if (zoneIdStr != null && !zoneIdStr.isBlank()) this.zoneId = ZoneId.of(zoneIdStr);
        updateClock();
    }

    public boolean isAutoStart() { return autoStart; }
    public void setAutoStart(boolean autoStart) { this.autoStart = autoStart; }
    
}
