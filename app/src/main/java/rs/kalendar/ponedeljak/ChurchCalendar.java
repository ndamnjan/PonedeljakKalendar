package rs.kalendar.ponedeljak;

import java.util.*;

final class ChurchCalendar {
    // Julian month and day. Short names cross-checked with pravoslavnikalendar.at/sr-Latn/kalendar.
    private static final String[][] FIXED = {
        { // 1
            "Mali Božić · Obrezanje Hristovo · Vasilije Veliki · Srpska nova godina",
            "Serafim Sarovski i Silvestar",
            "Malahija i Gordije",
            "Sedamdeset apostola i Jevstatije Srpski",
            "Zimski Krstovdan · Teopemt i Teona",
            "Bogojavljenje",
            "Jovanjdan · Sveti Jovan Krstitelj",
            "Julijan, Vasilisa, Georgije Hozevit i Grigorije Ohridski",
            "Polievkt i Filip Moskovski",
            "Grigorije Niski i Dometijan",
            "Teodosije Veliki i Mihailo Klopski",
            "Tatijana · Mlekopitateljica",
            "Ermil i Stratonik",
            "Savindan · Sveti Sava",
            "Pavle Tivejski i Gavrilo Lesnovski",
            "Časne verige apostola Petra · Romilo Ravanički",
            "Antonije Veliki",
            "Atanasije Veliki i Maksim Srpski",
            "Makarije Egipatski i Marko Efeski",
            "Jevtimije Veliki",
            "Maksim Ispovednik i Neofit",
            "Timotej i Anastasije",
            "Kliment Ankirski",
            "Ksenija Rimska, Ksenija Petrogradska i Vavila",
            "Grigorije Bogoslov, Publije i Grigorije Pećki",
            "Ksenofont i Marija sa sinovima",
            "Prenos moštiju Jovana Zlatoustog · Danilo Karlovački",
            "Jefrem i Isak Sirin",
            "Prenos moštiju Ignjatija Bogonosca",
            "Sveta tri jerarha · Ipolit Rimski",
            "Kir i Jovan",
        },
        { // 2
            "Sveti Trifun · Trifundan",
            "Sretenje Gospodnje",
            "Simeon Bogoprimac, Ana i Jakov Srpski",
            "Isidor Pelusiot i Nikolaj Studit",
            "Agatija i Polievkt",
            "Fotije i Vukol",
            "Partenije i Luka Eladski",
            "Teodor Stratilat, Zaharija i Sava II",
            "Nikifor",
            "Haralampije",
            "Vlasije i Đorđe Kratovac",
            "Meletije Antiohijski",
            "Simeon Mirotočivi i Martinijan",
            "Ćirilovdan · Kirilo Slovenski i Avksentije",
            "Onisim, Jevsevije i Teodor Komogovinski",
            "Pamfil, Porfirije i drugovi",
            "Teodor Tiron",
            "Lav Rimski i Flavijan",
            "Arhip, Filimon i Apfija",
            "Lav Katanski",
            "Timotej i Evstatije",
            "Evgenijski mučenici",
            "Polikarp Smirnski",
            "Prvo i drugo obretenje glave Jovana Krstitelja",
            "Tarasije",
            "Porfirije Gaski",
            "Prokopije Dekapolit i Talalej",
            "Vasilije Ispovednik",
            "Kasijan Rimljanin",
        },
        { // 3
            "Evdokija",
            "Teodot Kirinejski",
            "Evtropije, Kleonik i Vasilisk",
            "Gerasim Jordanski",
            "Konon i Marko Podvižnik",
            "Amorejski mučenici",
            "Hersonski sveštenomučenici",
            "Teofilakt Nikomidijski",
            "Mladenci · Sevastijski i momišićki mučenici",
            "Kodrat Korintski",
            "Sofronije Jerusalimski",
            "Simeon Novi Bogoslov, Teofan i Grigorije Dvojeslov",
            "Prenos moštiju patrijarha Nikifora",
            "Benedikt Nursijski",
            "Agapije i drugovi",
            "Aristovul i Savin",
            "Aleksije Čovek Božji",
            "Kirilo Jerusalimski",
            "Hrizant, Darija i Simeon Dajbapski",
            "Mučenici lavre Save Osvećenog",
            "Jakov Katanski i Serapion",
            "Vasilije Ankirski",
            "Nikon i drugovi",
            "Zaharije, Artimije i Irinej Bački",
            "Blagovesti",
            "Sabor arhangela Gavrila",
            "Matrona Solunska",
            "Ilarion Ispovednik",
            "Marko Aretuski",
            "Jovan Lestvičnik",
            "Ipatije Gangriski",
        },
        { // 4
            "Marija Egipćanka",
            "Tit Čudotvorac",
            "Nikita Ispovednik",
            "Josif Himnograf i Georgije Malein",
            "Agatopod i Teodul",
            "Evtihije Carigradski",
            "Georgije Mitilenski",
            "Irodion, Agav i Ruf",
            "Evpsihije",
            "Terentije",
            "Antipa",
            "Vasilije Ispovednik",
            "Artemon",
            "Martin Rimski",
            "Aristarh, Pud i Trofim",
            "Agapija, Hionija i Irina",
            "Simeon Persijski",
            "Jovan Dekapolit",
            "Jovan Vethopešternik i Matrona Moskovska",
            "Nikolaj Žički, Teodor Trihina i Joasaf",
            "Januarije",
            "Teodor Sikeot i Platon Banjalučki",
            "Đurđevdan · Sveti Georgije",
            "Sava Stratilat, Sava Erdeljski i Branko",
            "Markovdan · Sveti Marko",
            "Vasilije Amasijski",
            "Spaljivanje moštiju Svetog Save · Simeon Jerusalimski",
            "Jason i Sosipatr",
            "Sveti Vasilije Ostroški i Vasilije Pećki",
            "Jakov Zevedejev",
        },
        { // 5
            "Jeremija",
            "Atanasije Veliki i Mihail",
            "Timotej i Mavra",
            "Pelagija Tarsijska",
            "Irina",
            "Prenos moštiju Svetog Save · Jov",
            "Pojava Krsta u Jerusalimu",
            "Jovan Bogoslov i Nedeljko Rakovički",
            "Letnji Sveti Nikola · Prenos moštiju · Isaija",
            "Simon Zilot i Isidora",
            "Sveti Ćirilo i Metodije",
            "Epifanije, German i Nikodim Srpski",
            "Glikerija",
            "Isidor Hioski i Maksim",
            "Pahomije i Ahilije",
            "Teodor Vršački, Vukašin i surdulički mučenici",
            "Andronik i Junija",
            "Teodot Ankirski i sedam devica",
            "Patrikije Pruski",
            "Talalej i Stefan Piperski",
            "Konstantin i Jelena · Jelena Dečanska",
            "Jovan Vladimir i Vasilisk",
            "Mihailo Sinadski",
            "Simeon Divnogorac",
            "Treće obretenje glave Jovana Krstitelja · Pivski mučenici",
            "Karp i Alfej · Zvorničko-tuzlanski mučenici",
            "Terapont i Jovan Ruski",
            "Nikita Halkidonski",
            "Teodosija Tirska",
            "Isakije Dalmatski",
            "Jerma i Ermije",
        },
        { // 6
            "Justin Ćelijski i Justin Filosof",
            "Nikifor i Erazmo",
            "Lukilijan i drugovi",
            "Mitrofan, Marta, Marija, Joanikije i Đorđe Bogić",
            "Dorotej i Petar Koriški",
            "Visarion i Ilarion",
            "Teodot Ankirski",
            "Teodor Stratilat",
            "Kirilo Aleksandrijski",
            "Timotej Bruski",
            "Vartolomej i Varnava · Dostojno jest",
            "Onufrije i Petar Atonski",
            "Akilina, Trifilije i žitomislićki mučenici",
            "Jelisej i Metodije",
            "Vidovdan · Knez Lazar i srpski mučenici · Amos",
            "Tihon Amatunski",
            "Manuil, Savel i Ismail",
            "Leontije, Ipatije i Teodul",
            "Juda, Pajsije i Jovan Šangajski",
            "Naum Ohridski i Metodije",
            "Julijan Tarsijski i Anastasija Srpska",
            "Jevsevije Samosatski",
            "Agripina",
            "Ivanjdan · Rođenje Jovana Krstitelja · Nikita Remezijanski",
            "Fevronija",
            "David Solunski",
            "Sampson",
            "Prenos moštiju Kira i Jovana · Dabrobosanski i mileševski mučenici",
            "Petrovdan · Sveti Petar i Pavle",
            "Pavlovdan · Dvanaest apostola · Jastrebarska i sisačka deca",
        },
        { // 7
            "Letnji Vrači · Kozma i Damjan",
            "Polaganje Bogorodičine rize",
            "Jakint i Anatolije",
            "Andrej Kritski, Marta, Sava i gornjokarlovački mučenici · Romanovi",
            "Atanasije Atonski, Sergije i dabrobosanski mučenici",
            "Sisoje Veliki",
            "Toma Malein i Akakije",
            "Sveti Prokopije",
            "Pankratije, Teodor i glamočki mučenici",
            "Nikopoljski mučenici i Antonije Pečerski",
            "Efimija i Olga",
            "Trojeručica · Proklo i Ilarije",
            "Sabor arhangela Gavrila · Stefan Savait",
            "Akila i Nikodim",
            "Kirik, Julita, Vladimir i velički mučenici",
            "Antinogen i Julija",
            "Ognjena Marija · Marina i livanjski mučenici",
            "Emilijan i Jakint",
            "Makrina, despot Stefan i Evgenija",
            "Ilindan · Sveti Ilija i Ilija Gruzijski",
            "Jezekilj, Simeon i Jovan",
            "Blaga Marija · Marija Magdalina i Foka",
            "Trofim i Teofil",
            "Hristina, Polikarp i prebilovački mučenici",
            "Uspenje Ane · Olimpijada i Evpraksija",
            "Trnova Petka · Paraskeva, Ermolaj i Sava III",
            "Pantelejmon i Kliment Ohridski",
            "Prohor, Nikanor, Timon, Parmen i Miloš",
            "Kalinik i Serafima",
            "Angelina Srpska, Sila i Siluan",
            "Gospojinske poklade · Evdokim i Julita",
        },
        { // 8
            "Početak Gospojinskog posta · Iznošenje Krsta · Makaveji",
            "Prenos moštiju Svetog Stefana",
            "Isakije, Dalmat i Faust",
            "Sedam efeskih mladića",
            "Evsignije",
            "Preobraženje Gospodnje",
            "Dometije i Or",
            "Zosim i Jakov Tumanski · Emilijan",
            "Matija i Antonije",
            "Lavrentije",
            "Evplo",
            "Fotije i Anikita",
            "Prenos moštiju Maksima Ispovednika · Ipolit",
            "Mihej",
            "Velika Gospojina · Uspenje Bogorodice",
            "Nerukotvoreni lik Hristov · Jevstatije II, Roman i Rafailo",
            "Patroklo i Miron",
            "Flor, Lavr i Jovan Rilski",
            "Andrej Stratilat",
            "Samuilo i Filip",
            "Tadej, Vasa sa sinovima i Rafailo Šišatovački",
            "Agatonik i Gorazd",
            "Irinej i Lup",
            "Evtihije, Sira i Kozma",
            "Prenos moštiju Vartolomeja · Tit",
            "Adrijan i Natalija · Bogorodica Vladimirska",
            "Pimen i Fanurije",
            "Mojsej Murin i Sava Pskovski",
            "Usekovanje glave Jovana Krstitelja",
            "Prenos moštiju Aleksandra Nevskog · Aleksandar, Jovan i Pavle",
            "Pojas Bogorodice · Jasenovački mučenici",
        },
        { // 9
            "Crkvena nova godina · Simeon Stolpnik",
            "Mamant i Jovan Posnik",
            "Antim, Teoktist i patrijarh Joanikije",
            "Petar Dabrobosanski, Stefan Tronoški, Vavila i Mojsej",
            "Zaharija i Jelisaveta",
            "Čudo arhangela Mihaila · Evdoksije i Arhip",
            "Sozont",
            "Mala Gospojina · Rođenje Bogorodice",
            "Joakim, Ana i Severijan",
            "Minodora, Mitrodora i Nimfodora",
            "Teodora, Sergije i German",
            "Avtonom",
            "Osvećenje hrama Vaskrsenja · Kornilije",
            "Krstovdan · Vozdviženje Časnog krsta",
            "Nikita i Josif Temišvarski",
            "Dorotej, Kiprijan i Jefimija",
            "Vera, Nada, Ljubav i Sofija",
            "Evmenije i Ariadna",
            "Trofim, Savatije i Dorimedont · Prenos moštiju Irineja Bačkog",
            "Jevstatije",
            "Kodrat",
            "Foka i Jona",
            "Začeće Jovana Krstitelja",
            "Tekla, Simon, Vladislav i David Srpski",
            "Efrosinija i Sergije Radonješki",
            "Sveti Jovan Bogoslov",
            "Kalistrat",
            "Hariton, Serafim, Avakum i Mardarije",
            "Miholjdan · Kirijak Otšelnik",
            "Grigorije i Mihail Kijevski",
        },
        { // 10
            "Pokrov Presvete Bogorodice · Ananija i Roman Slatkopojac",
            "Kiprijan, Justina i Andrej",
            "Dionisije i patrijarh Pajsije",
            "Jerotej, Stefan i Jelena Štiljanović",
            "Haritina i Dionisije",
            "Tomindan · Sveti Toma",
            "Srđevdan · Sergije i Vakho",
            "Pelagija i Taisa",
            "Jakov i despot Stefan Slepi",
            "Evlampije, Evlampija i Amvrosije",
            "Filip i Teofan",
            "Tarah, Prov, Andronik i Kozma",
            "Karp, Papil, Zlata i Bosiljka Pasjanska",
            "Sveta Petka · Paraskeva",
            "Lukijan i Jevtimije",
            "Longin Sotnik",
            "Osija i Andrej Kritski",
            "Lučindan · Sveti Luka i Petar Cetinjski",
            "Prohor Pčinjski, Joil, Jovan Rilski i Uar",
            "Artemije i Gerasim",
            "Ilarion Veliki, Ilarion Meglenski i Visarion",
            "Averkije i efeski mladići",
            "Jakov Jerusalimski",
            "Areta i drugovi",
            "Markijan i Martirije",
            "Mitrovdan · Sveti Dimitrije",
            "Nestor",
            "Arsenije Sremac, Terentije i Stefan Savait",
            "Avramije i Anastasija",
            "Kralj Milutin, Teoktist, Jelena, Varnava, Zinovije i Zinovija",
            "Stahije, Amplije, Urvan i Epimah",
        },
        { // 11
            "Sveti Vrači · Kozma i Damjan",
            "Akindin i Pigasije",
            "Đurđic · Obnova hrama Svetog Georgija · Akepsim",
            "Joanikije, Nikandar i Ermej",
            "Galaktion i Epistima",
            "Pavle Ispovednik i Varlaam",
            "Melitinski mučenici i Lazar",
            "Aranđelovdan · Arhangel Mihailo i nebeske sile",
            "Nektarije Eginski, Onisifor, Porfirije, Matrona i Teoktista",
            "Olimp, Erast i Rodion",
            "Mratindan · Stefan Dečanski, Mina i Teodor Studit",
            "Jovan Milostivi i Nil",
            "Jovan Zlatousti",
            "Božićne poklade · Filip i Grigorije Palama",
            "Početak Božićnog posta · Gurije, Samon i Aviv",
            "Matej",
            "Grigorije Čudotvorac, Maksim i Sevastijan",
            "Platon, Roman i Varul",
            "Avdija, Varlaam, Joasaf i Porfirije",
            "Grigorije Dekapolit i Proklo",
            "Vavedenje Presvete Bogorodice",
            "Filimon, Apfija, Arhip i Kikilija",
            "Amfilohije, Grigorije i Aleksandar Nevski",
            "Ekaterina i Merkurije",
            "Kliment i Petar Aleksandrijski",
            "Alimpije Stolpnik",
            "Jakov Persijanac, Jakov Rostovski i Paladije",
            "Stefan, Irinarh i Hristo",
            "Paramon, Filumen, Akakije i Mardarije",
            "Andrej Prvozvani",
        },
        { // 12
            "Naum i Filaret",
            "Car Uroš, Joanikije Devički i Avakum",
            "Sofonije i Jovan Ćutljivi",
            "Varvara i Jovan Damaskin",
            "Sava Osvećeni i Nektarije",
            "Nikoljdan · Sveti Nikola",
            "Amvrosije i Grigorije Gornjački",
            "Patapije, Sosten i Apolo",
            "Začeće Svete Ane · Proročica Ana",
            "Mina i despot Jovan",
            "Danilo Stolpnik",
            "Spiridon Čudotvorac",
            "Evstratije i patrijarh Gavrilo",
            "Tirs, Levkije, Filimon i Apolonije",
            "Elevterije i Pavle",
            "Agej i Teofanija",
            "Danilo, tri mladića, Avakum i Pajsije",
            "Sevastijan i Modest",
            "Bonifatije",
            "Ignjatije Bogonosac i Danilo II",
            "Julijana i Petar Kijevski",
            "Anastasija i Nikifor Leprozni",
            "Tucindan · Naum Ohridski i kritski mučenici",
            "Badnji dan · Evgenija",
            "Božić · Rođenje Hristovo",
            "Sabor Presvete Bogorodice",
            "Stevanjdan · Sveti Stefan",
            "Nikomidijski mučenici",
            "Vitlejemski mladenci",
            "Anisija i Teodora",
            "Melanija i Dositej Zagrebački",
        },
    };

    private static void add(Map<Integer,String> days, Calendar base, int offset, String name) {
        Calendar date = (Calendar) base.clone();
        date.add(Calendar.DATE, offset);
        int key = Entry.key(date);
        if (days.containsKey(key)) days.put(key, days.get(key).isEmpty() ? name : name + " · " + days.get(key));
    }

    private static Calendar before(int year, int month, int day, int weekday) {
        Calendar c = new GregorianCalendar(year, month-1, day);
        do { c.add(Calendar.DATE,-1); } while (c.get(Calendar.DAY_OF_WEEK) != weekday);
        return c;
    }

    // Curated feast and slava labels, keyed by Julian month and day.
    private static String highlight(int julianDate) {
        switch (julianDate) {
            case 1224: return "Badnji dan";
            case 1225: return "Božić";
            case 1226: return "Sabor Presvete Bogorodice";
            case 1227: return "Stevanjdan";
            case 101: return "Mali Božić · Sveti Vasilije Veliki";
            case 105: return "Zimski Krstovdan";
            case 106: return "Bogojavljenje";
            case 107: return "Jovanjdan";
            case 114: return "Sveti Sava · Savindan";
            case 130: return "Sveta tri jerarha";
            case 201: return "Sveti Trifun";
            case 202: return "Sretenje Gospodnje";
            case 213: return "Sveti Simeon Mirotočivi";
            case 309: return "Mladenci";
            case 325: return "Blagovesti";
            case 423: return "Đurđevdan";
            case 425: return "Markovdan";
            case 429: return "Sveti Vasilije Ostroški";
            case 509: return "Letnji Sveti Nikola";
            case 511: return "Sveti Ćirilo i Metodije";
            case 521: return "Sveti Konstantin i Jelena";
            case 615: return "Vidovdan";
            case 624: return "Ivanjdan";
            case 629: return "Petrovdan";
            case 630: return "Pavlovdan";
            case 701: return "Letnji Vrači";
            case 708: return "Sveti Prokopije";
            case 717: return "Ognjena Marija";
            case 720: return "Ilindan";
            case 722: return "Blaga Marija";
            case 726: return "Trnova Petka";
            case 727: return "Sveti Pantelejmon";
            case 806: return "Preobraženje Gospodnje";
            case 815: return "Velika Gospojina";
            case 829: return "Usekovanje glave Svetog Jovana Krstitelja";
            case 908: return "Mala Gospojina";
            case 914: return "Krstovdan";
            case 929: return "Miholjdan";
            case 1001: return "Pokrov Presvete Bogorodice";
            case 1006: return "Tomindan";
            case 1007: return "Srđevdan";
            case 1014: return "Sveta Petka";
            case 1018: return "Lučindan · Sveti Luka";
            case 1026: return "Mitrovdan";
            case 1101: return "Sveti Vrači";
            case 1103: return "Đurđic";
            case 1108: return "Aranđelovdan";
            case 1111: return "Mratindan · Sveti Stefan Dečanski";
            case 1121: return "Vavedenje Presvete Bogorodice";
            case 1206: return "Nikoljdan · Sveti Nikola";
            default: return "";
        }
    }

    static Map<Integer,String> year(int year) {
        return year(year, false);
    }

    static Map<Integer,String> year(int year, boolean highlights) {
        Map<Integer,String> days = new LinkedHashMap<>();
        Calendar civil = new GregorianCalendar(year, 0, 1, 12, 0);
        GregorianCalendar julian = new GregorianCalendar(civil.getTimeZone());
        julian.setGregorianChange(new Date(Long.MAX_VALUE));
        while (civil.get(Calendar.YEAR) == year) {
            julian.setTimeInMillis(civil.getTimeInMillis());
            int month = julian.get(Calendar.MONTH), day = julian.get(Calendar.DATE);
            days.put(Entry.key(civil), highlights ? highlight((month+1)*100+day) : FIXED[month][day-1]);
            civil.add(Calendar.DATE, 1);
        }
        Calendar e = Holidays.easter(year);
        if (!highlights) add(days, e, -70, "Nedelja mitara i fariseja");
        if (!highlights) add(days, e, -63, "Nedelja bludnog sina");
        add(days, e, -57, "Zimske zadušnice");
        if (!highlights) add(days, e, -56, "Mesne poklade");
        if (!highlights) add(days, e, -49, "Bele poklade · Nedelja praštanja");
        if (!highlights) add(days, e, -48, "Čisti ponedeljak · Početak Velikog posta");
        add(days, e, -43, "Todorova subota · Todorica");
        if (!highlights) add(days, e, -42, "Nedelja pravoslavlja");
        if (!highlights) add(days, e, -35, "Nedelja Grigorija Palame");
        if (!highlights) add(days, e, -28, "Krstopoklona nedelja");
        if (!highlights) add(days, e, -21, "Sredoposna nedelja · Jovan Lestvičnik");
        if (!highlights) add(days, e, -18, "Prvo bdenije");
        if (!highlights) add(days, e, -16, "Drugo bdenije");
        if (!highlights) add(days, e, -15, "Akatistna subota");
        if (!highlights) add(days, e, -14, "Gluva nedelja · Marija Egipćanka");
        add(days, e, -8, "Lazareva subota · Vrbica");
        add(days, e, -7, "Cveti · Ulazak Hristov u Jerusalim");
        if (!highlights) add(days, e, -6, "Veliki ponedeljak");
        if (!highlights) add(days, e, -5, "Veliki utorak");
        if (!highlights) add(days, e, -4, "Velika sreda");
        add(days, e, -3, "Veliki četvrtak");
        add(days, e, -2, "Veliki petak");
        add(days, e, -1, "Velika subota");
        add(days, e, 0, "Vaskrs · Uskrs · Vaskrsenje Hristovo");
        add(days, e, 1, "Vaskršnji ponedeljak");
        add(days, e, 2, "Vaskršnji utorak");
        if (!highlights) add(days, e, 5, "Istočni petak");
        add(days, e, 7, "Tomina nedelja");
        add(days, e, 8, "Pobusani ponedeljak");
        if (!highlights) add(days, e, 14, "Nedelja mironosica");
        if (!highlights) add(days, e, 21, "Nedelja raslabljenog");
        if (!highlights) add(days, e, 24, "Prepolovljenje");
        if (!highlights) add(days, e, 28, "Nedelja Samarjanke");
        if (!highlights) add(days, e, 35, "Nedelja slepog");
        if (!highlights) add(days, e, 38, "Odanije Vaskrsa");
        add(days, e, 39, "Spasovdan · Vaznesenje Gospodnje");
        if (!highlights) add(days, e, 42, "Nedelja otaca Prvog vaseljenskog sabora");
        add(days, e, 48, "Duhovske zadušnice · Letnje zadušnice");
        add(days, e, 49, "Duhovi · Trojice · Pedesetnica");
        add(days, e, 50, "Duhovski ponedeljak");
        add(days, e, 51, "Duhovski utorak");
        if (!highlights) add(days, e, 56, "Nedelja svih svetih · Petrovske poklade");
        if (!highlights) add(days, e, 57, "Početak Petrovskog posta");
        add(days, before(year,10,12,Calendar.SATURDAY), 0, "Miholjske zadušnice");
        add(days, before(year,11,8,Calendar.SATURDAY), 0, "Mitrovske zadušnice");
        add(days, before(year,9,14,Calendar.SUNDAY), 0, "Sabor srpskih svetitelja");
        for (int y = year; y <= year+1; y++) {
            Calendar fathers = before(y,1,7,Calendar.SUNDAY);
            add(days, fathers,-14,"Detinjci");
            add(days, fathers,-7,"Materice");
            add(days, fathers,0,"Oci");
        }
        if (highlights) days.values().removeAll(Collections.singleton(""));
        return days;
    }
}
