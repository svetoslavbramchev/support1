package com.support.play.module.foundation.netcore.datashield;

class EnoraKitCommonHelper {
    public static String bytesToHex(byte[] data) {
        if (data == null) {
            return null;
        }

        int len = data.length;
        StringBuilder str = new StringBuilder();
        for (byte datum : data) {
            if ((datum & 0xFF) < 16)
                str.append("0").append(Integer.toHexString(datum & 0xFF));
            else
                str.append(Integer.toHexString(datum & 0xFF));
        }
        return str.toString();
    }

}
