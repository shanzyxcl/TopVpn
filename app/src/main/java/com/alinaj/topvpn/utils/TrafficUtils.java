package com.alinaj.topvpn.utils;

import android.net.TrafficStats;

import java.util.ArrayList;
import java.util.List;

/**
 * @developer_ Name: N Brand Name: N, https://t.me/n
 * @date 2026/01/11
 */

public class TrafficUtils {

    private static long totalUpload = 0;
    private static long totalDownload = 0;

    public static List<Long> getData() {

        List<Long> allData = new ArrayList<>();

        boolean isConnected = StatisticsGraphData.getStatisticData().getDataTransferStats().isConnected();

        if (!isConnected) {
            allData.add(0L);
            allData.add(0L);
            totalDownload = TrafficStats.getTotalRxBytes();
            totalUpload = TrafficStats.getTotalTxBytes();
            return allData;
        }

        long newTotalDownload, incDownload, newTotalUpload, incUpload;

        if (totalDownload == 0) {
            totalDownload = TrafficStats.getTotalRxBytes();
        }

        if (totalUpload == 0) {
            totalUpload = TrafficStats.getTotalTxBytes();
        }

        newTotalDownload = TrafficStats.getTotalRxBytes();
        incDownload = newTotalDownload - totalDownload;

        newTotalUpload = TrafficStats.getTotalTxBytes();
        incUpload = newTotalUpload - totalUpload;

        totalDownload = newTotalDownload;
        totalUpload = newTotalUpload;

        allData.add(incDownload);
        allData.add(incUpload);

        return allData;
    }
}

