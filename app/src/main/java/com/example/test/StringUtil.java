package com.example.test;


/**
 * @author topwise
 */
class StringUtil {

    private static final String[] HEX_STRINGS;
    private static final int STRING_LEN = 256;

    static {
        HEX_STRINGS = new String[STRING_LEN];
        for (int i = 0; i < STRING_LEN; i++) {
            StringBuilder d = new StringBuilder(2);
            char ch = Character.forDigit((byte) i >> 4 & 0x0F, 16);
            d.append(Character.toUpperCase(ch));
            ch = Character.forDigit((byte) i & 0x0F, 16);
            d.append(Character.toUpperCase(ch));
            HEX_STRINGS[i] = d.toString();
        }

    }

    private static String hexString(byte[] b, int offset, int len) {
        String ret = "";
        try {
            if (b == null) {
                return "";
            }
            StringBuilder d = new StringBuilder(len * 2);
            len += offset;
            for (int i = offset; i < len; i++) {
                d.append(HEX_STRINGS[(int) b[i] & 0xFF]);
            }
            ret = d.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ret;
    }

    static String hexString(byte[] b) {
        if (b == null) {
            return "";
        }
        return hexString(b, 0, b.length);
    }

    private static byte[] hex2byte(byte[] b, int offset, int len) {
        byte[] d = new byte[len];
        for (int i = 0; i < len * 2; i++) {
            int shift = i % 2 == 1 ? 0 : 4;
            d[i >> 1] |= Character.digit((char) b[offset + i], 16) << shift;
        }
        return d;
    }

    static byte[] hex2byte(String s) {
        if (s.length() % 2 == 0) {
            return hex2byte(s.getBytes(), 0, s.length() >> 1);
        } else {
            return hex2byte("0" + s);
        }
    }

}
