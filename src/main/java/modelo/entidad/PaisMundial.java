package modelo.entidad;

public enum PaisMundial {
    CAN("Canadá"),
    MEX("México"),
    USA("Estados Unidos"),

    AUS("Australia"),
    IRQ("Irak"),
    IRN("Irán"),
    JPN("Japón"),
    JOR("Jordania"),
    QAT("Qatar"),
    KSA("Arabia Saudita"),
    KOR("Corea del Sur"),
    UZB("Uzbekistán"),

    ALG("Argelia"),
    CPV("Cabo Verde"),
    COD("RD Congo"),
    CIV("Costa de Marfil"),
    EGY("Egipto"),
    GHA("Ghana"),
    MAR("Marruecos"),
    SEN("Senegal"),
    RSA("Sudáfrica"),
    TUN("Túnez"),

    CUW("Curazao"),
    HAI("Haití"),
    PAN("Panamá"),

    ARG("Argentina"),
    BRA("Brasil"),
    COL("Colombia"),
    ECU("Ecuador"),
    PAR("Paraguay"),
    URU("Uruguay"),

    NZL("Nueva Zelanda"),

    AUT("Austria"),
    BEL("Bélgica"),
    BIH("Bosnia y Herzegovina"),
    CRO("Croacia"),
    CZE("Chequia"),
    ENG("Inglaterra"),
    FRA("Francia"),
    GER("Alemania"),
    NED("Países Bajos"),
    NOR("Noruega"),
    POR("Portugal"),
    SCO("Escocia"),
    ESP("España"),
    SWE("Suecia"),
    SUI("Suiza"),
    TUR("Türkiye");

    private final String nombre;

    PaisMundial(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        return this.name();
    }
}
