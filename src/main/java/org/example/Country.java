package org.example;

import java.util.HashMap;
import java.util.Map;

public enum Country {
    ALGERIA("ALG"),
    ARGENTINA("ARG"),
    AUSTRALIA("AUS"),
    AUSTRIA("AUT"),
    AZERBAIJAN("AZE"),
    BELGIUM("BEL"),
    BAHRAIN("BHR"),
    BRAZIL("BRZ"),
    BULGARIA("BUL"),
    CANADA("CAN"),
    CHILE("CHI"),
    CHINA("CHN"),
    CROATIA("CRO"),
    CZECHIA("CZE"),
    DENMARK("DEN"),
    ECUADOR("ECU"),
    FRANCE("FR"),
    UNITED_KINGDOM("GB"),
    GERMANY("GER"),
    GREECE("GR"),
    GUERNSEY("GUE"),
    HONG_KONG("HK"),
    NETHERLANDS("HOL"),
    HUNGARY("HUN"),
    INDIA("IND"),
    IRELAND("IRE"),
    ITALY("ITY"),
    JERSEY("JER"),
    JAPAN("JPN"),
    KOREA("KOR"),
    SAUDI_ARABIA("KSA"),
    MEXICO("MEX"),
    NORWAY("NOR"),
    MOROCCO("MOR"),
    NEW_ZEALAND("NZ"),
    PERU("PER"),
    POLAND("POL"),
    PORTUGAL("POR"),
    QATAR("QA"),
    RUSSIAN_FEDERATION("RUS"),
    SOUTH_AFRICA("SAF"),
    SERBIA("SER"),
    SINGAPORE("SIN"),
    SLOVENIA("SLO"),
    SPAIN("SPA"),
    SWEDEN("SWE"),
    SWITZERLAND("SWI"),
    TUNISIA("TUN"),
    TURKEY("TUR"),
    UNITED_ARAB_EMIRATES("UAE"),
    UKRAINE("UKR"),
    URUGUAY("URU"),
    UNITED_STATES_OF_AMERICA("USA"),
    VENEZUELA("VEN"),
    ZIMBABWE("ZIM");

    private final String code;

    private static final Map<String, Country> COUNTRY_MAP;

    static {
        COUNTRY_MAP = new HashMap<String, Country>();
        for (var country: values()) {
            COUNTRY_MAP.put(country.code, country);
        }
    }

    private Country(String code) {
        this.code = code;
    }

    public String code() {
        return this.code;
    }

    public int birthMonth() {
        return switch (this) {
            case ARGENTINA,
                BRAZIL,
                CHILE,
                PERU,
                URUGUAY,
                ZIMBABWE -> 7;
            case AUSTRALIA, NEW_ZEALAND, SOUTH_AFRICA -> 8;
            default -> 0;
        };
    }

    public static Country findByCode(String code) {
        var found = COUNTRY_MAP.get(code);
        if (found == null) {
            throw new IllegalArgumentException(code);
        }
        return found;
    }
}
