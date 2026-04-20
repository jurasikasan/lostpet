package com.lostpet.backend;

import java.text.DateFormat;
import java.text.SimpleDateFormat;

public class DateUtils {

    private DateUtils() {}

    public static DateFormat ISO_DATE_FORMAT = new SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.S'Z'"
    );
}
