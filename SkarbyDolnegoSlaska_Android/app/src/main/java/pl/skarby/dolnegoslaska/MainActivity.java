package pl.skarby.dolnegoslaska;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Color;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private final int INK = Color.rgb(32, 39, 48);
    private final int MUTED = Color.rgb(103, 113, 126);
    private final int PAPER = Color.rgb(246, 244, 238);
    private final int GOLD = Color.rgb(151, 105, 35);
    private final List<Entry> entries = new ArrayList<>();
    private final Set<String> favorites = new HashSet<>();
    private String selectedCategory = "Wszystko";
    private String searchText = "";
    private LinearLayout results;
    private TextView countLabel;
    private SharedPreferences prefs;

    static class Entry {
        String id, title, area, category, status, summary, story, visit, caution, source, mapQuery;
        Entry(String id, String title, String area, String category, String status,
              String summary, String story, String visit, String caution, String source, String mapQuery) {
            this.id=id; this.title=title; this.area=area; this.category=category; this.status=status;
            this.summary=summary; this.story=story; this.visit=visit; this.caution=caution;
            this.source=source; this.mapQuery=mapQuery;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("skarby_settings", MODE_PRIVATE);
        favorites.addAll(prefs.getStringSet("favorites", new HashSet<String>()));
        seed();
        showHome();
    }

    private void seed() {
        entries.add(new Entry("sredzki","Skarb Średzki","Środa Śląska / Wrocław","Skarby","POTWIERDZONE ZNALEZISKO",
            "Średniowieczny depozyt monet i klejnotów, odkrywany etapami w latach 1985 i 1988.",
            "Skarb Średzki jest jednym z najsłynniejszych znalezisk średniowiecznych w Europie. W jego skład weszły m.in. srebrne monety, złote monety oraz klejnoty koronne. Znalezisko nie jest „zaginionym skarbem do odnalezienia” — zostało zabezpieczone i opracowane przez muzealników.",
            "Historię odkrycia poznasz w Środzie Śląskiej; obiekty i dokumentację udostępnia Muzeum Narodowe we Wrocławiu.",
            "Nie prowadź poszukiwań w miejscu odkrycia. To dziedzictwo archeologiczne, a nie wskazówka do wykopalisk.",
            "https://muzeumcyfrowe.mnwr.pl/kolekcja/skarb-sredzki","Środa Śląska, Dolnośląskie, Polska"));
        entries.add(new Entry("glogowski","Skarb z Głogowa","Głogów","Skarby","POTWIERDZONE ZNALEZISKO",
            "W 1987 roku odkryto ogromny średniowieczny depozyt srebrnych monet.",
            "Skarb odkryto podczas prac melioracyjnych. Muzealne opracowanie podaje 20 638 całych srebrnych monet, liczne fragmenty oraz srebrne sztabki. To udokumentowane znalezisko, a nie legenda o nieodnalezionym depozycie.",
            "Muzeum Archeologiczno-Historyczne w Głogowie — sprawdź aktualną dostępność ekspozycji przed wizytą.",
            "Nie szukaj samodzielnie w miejscu odkrycia ani na terenach prywatnych.",
            "https://www.muzeum.glogow.pl/index.php?c=article&id=133","Muzeum Archeologiczno-Historyczne w Głogowie, Głogów, Polska"));
        entries.add(new Entry("zlotystok","Kopalnia Złota","Złoty Stok","Skarby","HISTORIA GÓRNICTWA",
            "Dawne górnictwo złota, sztolnie, podziemny wodospad i trasy turystyczne.",
            "Złoty Stok ma wielowiekową historię wydobycia złota i arsenu. Dzisiejsza atrakcja pokazuje fragmenty podziemnego dziedzictwa górniczego. To dobre miejsce, by poznać realną historię złota na Dolnym Śląsku bez szukania niepotwierdzonych depozytów.",
            "Oficjalna trasa turystyczna Kopalni Złota; bilety i zasady na stronie operatora.",
            "Do podziemi wchodź wyłącznie trasą udostępnioną turystom i z przewodnikiem.",
            "https://kopalniazlota.pl/atrakcje/kopalnia-zlota/","Kopalnia Złota, ul. Złota 2, Złoty Stok, Polska"));
        entries.add(new Entry("zlotoryja","Złotoryja — tradycje złota","Złotoryja","Skarby","HISTORIA",
            "Miasto związane z historycznym wydobyciem złota i tradycją płukania kruszcu.",
            "Złotoryja należy do najstarszych ośrodków górniczych regionu. Jej historia przypomina, że złoto na Dolnym Śląsku to nie tylko opowieści o skarbach, lecz także udokumentowane górnictwo, osadnictwo i rzemiosło.",
            "Odwiedź centrum miasta i sprawdź lokalne wydarzenia związane z płukaniem złota.",
            "Nie traktuj historycznych wyrobisk ani terenów górniczych jako tras do samodzielnej eksploracji.",
            "https://dolnyslask.travel/","Złotoryja, Dolnośląskie, Polska"));
        entries.add(new Entry("zloto-pociag","Legenda o Złotym Pociągu","Wałbrzych","Legendy","LEGENDA / BRAK POTWIERDZENIA",
            "Opowieść o rzekomym pociągu z kosztownościami ukrytym pod koniec II wojny światowej.",
            "Historia Złotego Pociągu stała się jedną z najsłynniejszych współczesnych legend regionu. Mimo licznych poszukiwań i medialnych doniesień nie ma potwierdzonego odkrycia pociągu ze skarbem. W aplikacji legenda jest wyraźnie oddzielona od faktów historycznych.",
            "Poznaj historię regionu w Wałbrzychu i odwiedź legalnie udostępnione atrakcje, np. Zamek Książ.",
            "Nie wchodź na tory, nasypy kolejowe, tereny budowy ani zamknięte obiekty. Nie podejmuj samodzielnych wykopów.",
            "https://www.ksiaz.walbrzych.pl/turystyka/podziemia","Wałbrzych, Dolnośląskie, Polska"));
        entries.add(new Entry("riese","Kompleks Riese — historia","Góry Sowie","II wojna","UDOKUMENTOWANA HISTORIA",
            "Nazwą Riese określano system wojennych budów i podobozów związanych z KL Gross-Rosen.",
            "Budowę prowadzono w latach 1943–1945. W przedsięwzięciu wykorzystywano więźniów, robotników przymusowych i jeńców. Dokumentacja Muzeum Gross-Rosen opisuje sieć podobozów oraz tragiczny los więźniów. Przeznaczenie części podziemi pozostaje przedmiotem badań i dyskusji.",
            "Zwiedzaj wyłącznie oficjalnie udostępnione obiekty, np. Osówkę, Włodarz i Sztolnie Walimskie.",
            "To miejsce pamięci ofiar pracy przymusowej. Nie eksploruj zamkniętych sztolni ani terenów obozowych na własną rękę.",
            "https://www.gross-rosen.eu/historia-kl-gross-rosen/kompleks-riese","Góry Sowie, Dolnośląskie, Polska"));
        entries.add(new Entry("osowka","Podziemne Miasto Osówka","Sierpnica / Głuszyca","Podziemia","OFICJALNA TRASA TURYSTYCZNA",
            "Jeden z udostępnionych turystycznie kompleksów związanych z projektem Riese.",
            "Osówka obejmuje podziemne korytarze, hale i obiekty naziemne budowane w czasie II wojny światowej. Historia obiektu jest związana z pracą więźniów i robotników przymusowych. Operator prowadzi zwiedzanie z przewodnikiem i publikuje regulamin oraz harmonogram.",
            "Podziemne Miasto Osówka, Sierpnica — wybierz trasę i sprawdź godziny oraz rezerwacje na oficjalnej stronie.",
            "Nie schodź poza oznakowaną trasę. W podziemiach obowiązują zasady operatora i ograniczenia bezpieczeństwa.",
            "https://www.osowka.pl/","Podziemne Miasto Osówka, Sierpnica, Polska"));
        entries.add(new Entry("ksiaz","Zamek Książ i podziemia","Wałbrzych","Podziemia","ZABYTEK + HISTORIA WOJENNA",
            "Zamek, którego podziemia są częścią historii budowy Riese.",
            "Podziemna trasa pokazuje wybetonowane hale i korytarze powstałe w czasie wojny. Oficjalny opis zamku omawia znane fragmenty podziemi oraz hipotezy dotyczące ich planowanego przeznaczenia. Hipotez nie należy przedstawiać jako dowiedzionych faktów.",
            "Zamek Książ, ul. Piastów Śląskich 1, Wałbrzych. Podziemia zwiedza się z przewodnikiem.",
            "Nie próbuj docierać do zasypanych szybów, zamkniętych korytarzy ani stref technicznych.",
            "https://www.ksiaz.walbrzych.pl/turystyka/podziemia","Zamek Książ, ul. Piastów Śląskich 1, Wałbrzych, Polska"));
        entries.add(new Entry("wlodarz","Podziemia Włodarza","Góry Sowie / Jugowice","Podziemia","OFICJALNA TRASA TURYSTYCZNA",
            "Jeden z kompleksów podziemnych projektu Riese, udostępniany do zwiedzania.",
            "Włodarz należy do kompleksów drążonych w Górach Sowich w czasie II wojny światowej. Opowieści o ukrytych kosztownościach i nieznanych komorach należy traktować jako niepotwierdzone, dopóki nie potwierdzą ich wiarygodne źródła.",
            "Sprawdź oficjalną ofertę zwiedzania i dostępność tras przed wyjazdem.",
            "Nie wchodź do nieudostępnionych wyrobisk. Podziemia mogą być zalane, niestabilne i niebezpieczne.",
            "https://www.gory-sowie.pl/historia/projekt-riese/","Kompleks Włodarz, Jugowice, Dolnośląskie, Polska"));
        entries.add(new Entry("walim","Sztolnie Walimskie — Rzeczka","Walim","Podziemia","OFICJALNA TRASA TURYSTYCZNA",
            "Udostępniona część kompleksu Riese z ekspozycją historyczną.",
            "Sztolnie Walimskie przybliżają historię budowy podziemi w Górach Sowich, wykorzystania pracy więźniów i niedokończonego przedsięwzięcia z lat wojny.",
            "Sztolnie Walimskie, Rzeczka — zwiedzanie z przewodnikiem według harmonogramu operatora.",
            "Nie opuszczaj trasy turystycznej i stosuj się do poleceń obsługi.",
            "https://sztolnie.pl/historia/","Sztolnie Walimskie, Rzeczka, Walim, Polska"));
        entries.add(new Entry("kowary","Sztolnie i górnictwo w Kowarach","Kowary","Podziemia","HISTORIA GÓRNICTWA",
            "Podziemne dziedzictwo górnicze Karkonoszy, w tym historia wydobycia rud uranu.",
            "Kowary mają historię górnictwa i powojennego wydobycia rud uranu. Dzisiejsze trasy turystyczne pozwalają poznać fragment tej historii w kontrolowanych warunkach.",
            "Wybierz legalną trasę turystyczną i sprawdź aktualnego operatora oraz dostępność.",
            "Nie szukaj wejść do nieczynnych sztolni. Niektóre wyrobiska są niebezpieczne i zamknięte.",
            "https://dolnyslask.travel/","Kowary, Dolnośląskie, Polska"));
        entries.add(new Entry("czocha","Zamek Czocha — skarby i sekrety","Sucha / Leśna","Zamki","LEGENDA + ZABYTEK",
            "Średniowieczny zamek otoczony opowieściami o tajnych przejściach i ukrytych kosztownościach.",
            "Czocha jest autentycznym zabytkiem o bogatej historii. Opowieści o sekretnych przejściach, schowkach i skarbach są częścią lokalnej legendy i turystycznej narracji; każdą z nich warto oddzielać od potwierdzonych informacji historycznych.",
            "Zwiedzaj zamek w ramach oficjalnej oferty turystycznej.",
            "Nie próbuj otwierać zamkniętych przejść ani wchodzić do pomieszczeń niedostępnych dla zwiedzających.",
            "https://dolnyslask.travel/","Zamek Czocha, Sucha, Leśna, Polska"));
        entries.add(new Entry("bolkow","Zamek Bolków","Bolków","Zamki","ZABYTEK HISTORYCZNY",
            "Średniowieczna warownia na szlaku zamków Dolnego Śląska.",
            "Zamek Bolków jest cennym przykładem średniowiecznej architektury obronnej. Warto poznać jego dzieje, układ fortyfikacji i rolę w systemie obronnym regionu. Ewentualne opowieści o skarbach należy traktować jako legendy, a nie wskazówki do poszukiwań.",
            "Zwiedzanie w godzinach i na zasadach podanych przez zarządcę obiektu.",
            "Poruszaj się po udostępnionych częściach zamku; nie wspinaj się na mury ani ruiny poza trasą.",
            "https://dolnyslask.travel/","Zamek Bolków, Bolków, Polska"));
        entries.add(new Entry("grodziec","Zamek Grodziec","Grodziec / Zagrodno","Zamki","ZABYTEK HISTORYCZNY",
            "Warownia na bazaltowym wzgórzu z panoramą okolicy.",
            "Grodziec jest jednym z charakterystycznych zamków regionu. Jego położenie, przebudowy i historia tworzą znakomite tło do poznawania średniowiecznego Dolnego Śląska.",
            "Sprawdź aktualne godziny i wydarzenia na stronie zarządcy przed podróżą.",
            "Trzymaj się oznakowanych ścieżek i udostępnionych pomieszczeń.",
            "https://dolnyslask.travel/","Zamek Grodziec, Grodziec, Zagrodno, Polska"));
        entries.add(new Entry("srebrna","Twierdza Srebrna Góra","Srebrna Góra","Zamki","ZABYTEK HISTORYCZNY",
            "Rozległa górska twierdza z XVIII wieku, jedna z największych tego typu w Europie.",
            "Twierdza powstała jako pruski system obronny. Jej kazamaty, bastiony i historia wojskowa są dostępne do poznania podczas zorganizowanego zwiedzania.",
            "Zwiedzanie z przewodnikiem i wydarzenia według aktualnego kalendarza obiektu.",
            "Nie wchodź do zamkniętych kazamatów, szybów ani terenów technicznych.",
            "https://forty.pl/","Twierdza Srebrna Góra, Srebrna Góra, Polska"));
        entries.add(new Entry("klodzko","Twierdza Kłodzko","Kłodzko","Zamki","ZABYTEK HISTORYCZNY",
            "System fortyfikacji z rozległymi korytarzami i podziemnymi chodnikami kontrminerskimi.",
            "Twierdza Kłodzko to ważny zabytek architektury militarnej. Wybrane podziemne trasy są udostępniane turystom, dzięki czemu można poznać techniki obronne i historię miasta.",
            "Zwiedzanie wyznaczonymi trasami turystycznymi po zakupie biletu.",
            "Podziemne chodniki zwiedzaj wyłącznie w ramach trasy zorganizowanej.",
            "https://twierdza.klodzko.pl/","Twierdza Kłodzko, Kłodzko, Polska"));

        entries.add(new Entry("tajemnic","Muzeum Tajemnic i Eksploracji","Kamienna Góra","Legendy","MUZEUM / WERYFIKACJA HIPOTEZ",
            "Ekspozycja poświęcona eksploracji, odkryciom, dokumentom i polskim hipotezom skarbowym.",
            "Muzeum prezentuje efekty współczesnych badań i eksploracji, sprzęt, dokumentację oraz opowieści o głośnych poszukiwaniach. To dobre miejsce, by uczyć się odróżniania znalezisk potwierdzonych od teorii, które wymagają dalszej weryfikacji.",
            "Muzeum Tajemnic i Eksploracji, ul. Lubawska 4, Kamienna Góra. Sprawdź rezerwację i godziny przed wizytą.",
            "Zwiedzanie odbywa się w udostępnionej przestrzeni muzealnej; ekspozycja nie daje prawa do eksploracji terenów opisanych w opowieściach.",
            "https://dolnyslask.travel/obiekt/museo-dei-misteri-e-delle-esplorazioni","Muzeum Tajemnic i Eksploracji, Lubawska 4, Kamienna Góra, Polska"));
        entries.add(new Entry("grodno","Zamek Grodno","Zagórze Śląskie","Zamki","ZABYTEK HISTORYCZNY",
            "Średniowieczna warownia nad Jeziorem Bystrzyckim, z wieżą i ekspozycjami historycznymi.",
            "Zamek Grodno rozwijał się przez kolejne stulecia i zachował czytelny układ obronny. Jak wiele dolnośląskich zamków, obrósł opowieściami o duchach, tajnych przejściach i ukrytych kosztownościach. Te motywy należy czytać jako folklor, jeśli nie towarzyszy im dokumentacja.",
            "Zwiedzaj trasę udostępnioną przez zarządcę zamku; sprawdź godziny i zasady wejścia.",
            "Nie wchodź do ruin, piwnic ani pomieszczeń zamkniętych dla zwiedzających.",
            "https://dolnyslask.travel/atrakcje/la-route-europeenne-des-chateaux-et-des-palais","Zamek Grodno, Zagórze Śląskie, Polska"));
        entries.add(new Entry("swiny","Zamek Świny","Świny / Bolków","Zamki","ZABYTEK + RUINY",
            "Jedna z najstarszych warowni regionu, obecnie zachowana jako zespół ruin.",
            "Zamek w Świnach ma długą historię i wielokrotnie zmieniał właścicieli oraz funkcje. Jego ruiny są ważnym elementem krajobrazu historycznego okolic Bolkowa. Opowieści o skarbach zamkowych wymagają osobnego potwierdzenia źródłowego.",
            "Przed wyjazdem sprawdź aktualny status udostępnienia i zasady zwiedzania.",
            "Ruiny mogą mieć niestabilne fragmenty. Nie wspinaj się po murach i nie wchodź do stref wyłączonych.",
            "https://dolnyslask.travel/atrakcje/la-route-europeenne-des-chateaux-et-des-palais","Zamek Świny, Świny, Polska"));
        entries.add(new Entry("kamieniec","Pałac w Kamieńcu Ząbkowickim","Kamieniec Ząbkowicki","Zamki","ZABYTEK HISTORYCZNY",
            "Monumentalna neogotycka rezydencja Marianny Orańskiej z rozległymi tarasami.",
            "Pałac powstał w XIX wieku jako reprezentacyjna rezydencja. Jego dzieje łączą historię arystokracji, architektury, zmian własnościowych i powojennych losów zabytku. To przykład dziedzictwa, które warto poznawać na podstawie dokumentów i historii konserwacji, a nie legend o rzekomych skrytkach.",
            "Zwiedzanie pałacu i otoczenia według aktualnej oferty zarządcy.",
            "Nie wchodź do pomieszczeń remontowanych lub zamkniętych i respektuj oznakowanie parku.",
            "https://dolnyslask.travel/atrakcje/la-route-europeenne-des-chateaux-et-des-palais","Pałac Marianny Orańskiej, Kamieniec Ząbkowicki, Polska"));
        entries.add(new Entry("olesnica","Zamek Książąt Oleśnickich","Oleśnica","Zamki","ZABYTEK HISTORYCZNY",
            "Zespół zamkowy z reliktami gotyckiej warowni i renesansową przebudową.",
            "Zamek dokumentuje wielowarstwową historię księstwa oleśnickiego. W jego architekturze można prześledzić przemiany od średniowiecznej siedziby obronnej do rezydencji. W aplikacji będą tu dodawane osobne noty o władcach, przebudowach i źródłach.",
            "Sprawdź ofertę zwiedzania i dostępność wieży oraz komnat przed przyjazdem.",
            "Poruszaj się po trasach udostępnionych przez zarządcę.",
            "https://dolnyslask.travel/atrakcje/la-route-europeenne-des-chateaux-et-des-palais","Zamek Książąt Oleśnickich, Zamkowa 4, Oleśnica, Polska"));
        entries.add(new Entry("zabkowice","Zamek w Ząbkowicach Śląskich","Ząbkowice Śląskie","Zamki","ZABYTEK / PRACE REWITALIZACYJNE",
            "Ruiny renesansowego zamku z historią księstwa ziębickiego.",
            "Zamek jest ważnym świadectwem historii miasta i regionu. Stan udostępnienia może się zmieniać wraz z pracami zabezpieczającymi i rewitalizacyjnymi, dlatego przed wizytą trzeba sprawdzić aktualny komunikat miasta lub zarządcy.",
            "Zwiedzanie wyłącznie w terminach i zakresie ogłoszonym przez zarządcę.",
            "Nie wchodź na teren budowy ani do niezabezpieczonych ruin.",
            "https://dolnyslask.travel/atrakcje/la-route-europeenne-des-chateaux-et-des-palais","Zamek w Ząbkowicach Śląskich, Ząbkowice Śląskie, Polska"));
        entries.add(new Entry("stara-kopalnia","Stara Kopalnia","Wałbrzych","Podziemia","MUZEUM TECHNIKI I DZIEDZICTWA",
            "Centrum nauki i sztuki na terenie dawnej kopalni węgla kamiennego.",
            "Kompleks pozwala poznać przemysłową historię Wałbrzycha, pracę górników i technikę wydobycia. To inny rodzaj podziemnego dziedzictwa niż Riese: udokumentowana historia przemysłu, którą można poznać na oficjalnej trasie.",
            "Stara Kopalnia, ul. Wysockiego 29, Wałbrzych. Sprawdź dostępne trasy i godziny.",
            "Zwiedzaj wyłącznie z przewodnikiem i zgodnie z regulaminem obiektu.",
            "https://starakopalnia.pl/","Stara Kopalnia, Piotra Wysockiego 29, Wałbrzych, Polska"));
        entries.add(new Entry("archeologia-wro","Muzeum Archeologiczne we Wrocławiu","Wrocław","Skarby","MUZEUM / KONTEKST ARCHEOLOGICZNY",
            "Zbiory archeologiczne pokazujące pradzieje i średniowieczne dzieje Śląska.",
            "Muzeum w dawnym Arsenale Miejskim jest dobrym punktem startowym do poznania archeologii regionu. Kontekst muzealny pomaga zrozumieć, jak datuje się zabytki, dokumentuje stanowiska i dlaczego znaleziska powinny trafiać do instytucji naukowych.",
            "Arsenał Miejski, ul. Cieszyńskiego 9, Wrocław. Sprawdź bieżący program wystaw.",
            "Nie kopiuj lokalizacji stanowisk archeologicznych w celu samodzielnych wykopów. Znaleziska zgłaszaj właściwym służbom konserwatorskim.",
            "https://muzeum.miejskie.wroclaw.pl/","Muzeum Archeologiczne, Cieszyńskiego 9, Wrocław, Polska"));
        entries.add(new Entry("zajezdnia","Centrum Historii Zajezdnia","Wrocław","II wojna","MUZEUM / HISTORIA XX WIEKU",
            "Wystawa o powojennej historii Wrocławia i Dolnego Śląska, oparta na dokumentach i relacjach.",
            "Historia regionu po 1945 roku jest kluczowa dla zrozumienia powojennych migracji, zmian granic, przesiedleń i losów mienia. Centrum gromadzi świadectwa, fotografie i dokumenty, które pomagają oddzielać fakty od powojennych pogłosek o depozytach.",
            "Centrum Historii Zajezdnia, ul. Grabiszyńska 184, Wrocław.",
            "Szanuj zasady muzeum i pamięć osób, których dotyczą prezentowane historie.",
            "https://zajezdnia.org/","Centrum Historii Zajezdnia, Grabiszyńska 184, Wrocław, Polska"));
        entries.add(new Entry("twierdza-klodzko","Twierdza Kłodzko i podziemne chodniki","Kłodzko","Podziemia","ZABYTEK / OFICJALNA TRASA",
            "Rozbudowany system fortyfikacji z podziemnymi chodnikami kontrminerskimi.",
            "Twierdza jest jednym z najważniejszych przykładów nowożytnej architektury obronnej w regionie. Udostępnione trasy pokazują, jak projektowano obronę bastionową i podziemne korytarze. Nie należy utożsamiać tych historycznych chodników z legendami o skarbach.",
            "Zwiedzaj wyłącznie trasę turystyczną i sprawdź warianty biletów.",
            "Podziemne korytarze mogą być ciasne i nierówne; stosuj się do instrukcji przewodnika.",
            "https://twierdza.klodzko.pl/","Twierdza Kłodzko, Kłodzko, Polska"));
        entries.add(new Entry("muzeum-miedzi","Muzeum Miedzi w Legnicy","Legnica","Skarby","MUZEUM / HISTORIA REGIONU",
            "Muzeum prezentujące historię Legnicy i regionu, w tym dziedzictwo materialne Śląska.",
            "Zbiory muzealne pozwalają poznawać historię miasta, rzemiosło, numizmatykę i zabytki regionu. W kolejnych wersjach baza będzie uzupełniana o konkretne obiekty i katalogi muzealne wraz z ich proweniencją.",
            "Sprawdź aktualne wystawy i godziny otwarcia na stronie muzeum.",
            "Eksponaty oglądaj zgodnie z zasadami instytucji; nie traktuj muzealnych opisów jako instrukcji poszukiwań.",
            "https:// muzeum-miedzi.art.pl/","Muzeum Miedzi, Legnica, Polska"));
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    private void add(LinearLayout parent, View child, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(bottom);
        parent.addView(child, p);
    }
    private GradientDrawableLike unused() { return null; }

    private void showHome() {
        LinearLayout root = vertical();
        root.setBackgroundColor(PAPER);
        root.setPadding(dp(18), dp(20), dp(18), dp(14));
        ScrollView scroll = new ScrollView(this);
        LinearLayout body = vertical();
        scroll.addView(body);
        TextView brand = label("SKARBY", 13, GOLD, true);
        brand.setLetterSpacing(0.18f);
        add(body, brand, 2);
        TextView title = label("Dolny Śląsk", 30, INK, true);
        add(body, title, 4);
        TextView intro = label("Historia, tajemnice i legendy regionu — z rozróżnieniem faktów od opowieści.", 14, MUTED, false);
        add(body, intro, 16);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setHint("Szukaj miejsca, skarbu, miejscowości…");
        search.setPadding(dp(14), dp(8), dp(14), dp(8));
        search.setBackgroundColor(Color.WHITE);
        add(body, search, 12);

        HorizontalScrollView filters = new HorizontalScrollView(this);
        filters.setHorizontalScrollBarEnabled(false);
        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] cats = {"Wszystko","Skarby","II wojna","Podziemia","Zamki","Legendy","Ulubione"};
        for (String cat : cats) {
            Button b = new Button(this);
            b.setText(cat); b.setTextSize(11); b.setAllCaps(false);
            b.setPadding(dp(9), 0, dp(9), 0);
            b.setMinHeight(dp(38)); b.setMinimumHeight(dp(38));
            b.setOnClickListener(v -> { selectedCategory = cat; render(); });
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, dp(40));
            bp.rightMargin = dp(6); filterRow.addView(b, bp);
        }
        filters.addView(filterRow);
        add(body, filters, 12);

        countLabel = label("", 12, MUTED, true);
        add(body, countLabel, 8);
        results = vertical();
        body.addView(results);

        TextView footer = label("Ważne: aplikacja jest przewodnikiem historyczno-turystycznym. Nie zachęca do nielegalnych poszukiwań, wykopów ani wchodzenia do zamkniętych obiektów.", 12, MUTED, false);
        footer.setPadding(dp(12), dp(12), dp(12), dp(12));
        footer.setBackgroundColor(Color.rgb(235,231,220));
        add(body, footer, 4);
        TextView legal = label("Zasady poszukiwań zabytków mogą wymagać zgody właściciela terenu i zgłoszenia zgodnie z aktualnymi przepisami. Sprawdź prawo przed działaniem.", 11, MUTED, false);
        add(body, legal, 12);

        root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        setContentView(root);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { searchText=s.toString(); render(); }
            public void afterTextChanged(Editable e) {}
        });
        render();
    }

    private void render() {
        if (results == null) return;
        results.removeAllViews();
        int shown = 0;
        for (Entry e : entries) {
            boolean categoryMatch = selectedCategory.equals("Wszystko")
                || (selectedCategory.equals("Ulubione") && favorites.contains(e.id))
                || (selectedCategory.equals("Legendy") && e.category.equals("Legendy"))
                || e.category.equals(selectedCategory);
            String hay = (e.title+" "+e.area+" "+e.category+" "+e.summary+" "+e.status).toLowerCase(Locale.ROOT);
            boolean textMatch = searchText.trim().isEmpty() || hay.contains(searchText.trim().toLowerCase(Locale.ROOT));
            if (!categoryMatch || !textMatch) continue;
            shown++;
            LinearLayout card = vertical();
            card.setPadding(dp(15), dp(13), dp(15), dp(13));
            card.setBackgroundColor(Color.WHITE);
            card.setElevation(dp(1));
            TextView cat = label(e.category.toUpperCase(Locale.ROOT)+"  •  "+e.status, 10, GOLD, true);
            add(card, cat, 6);
            TextView name = label(e.title, 19, INK, true);
            add(card, name, 3);
            TextView area = label("⌖  "+e.area, 12, MUTED, false);
            add(card, area, 7);
            TextView desc = label(e.summary, 13, INK, false);
            add(card, desc, 0);
            card.setOnClickListener(v -> showDetails(e));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(10);
            results.addView(card, cp);
        }
        countLabel.setText(shown+" miejsc i historii");
        if (shown == 0) {
            TextView empty = label("Nic nie znaleziono. Zmień hasło lub kategorię.", 14, MUTED, false);
            add(results, empty, 10);
        }
    }

    private void showDetails(Entry e) {
        LinearLayout box = vertical();
        box.setPadding(dp(8), dp(4), dp(8), dp(4));
        TextView heading = label(e.category+"  •  "+e.status, 11, GOLD, true);
        add(box, heading, 8);
        TextView story = label(e.story, 15, INK, false);
        add(box, story, 12);
        TextView visitHead = label("JAK ODWIEDZIĆ", 12, GOLD, true);
        add(box, visitHead, 4);
        add(box, label(e.visit, 14, INK, false), 12);
        TextView cautionHead = label("BEZPIECZEŃSTWO I ODPOWIEDZIALNOŚĆ", 12, GOLD, true);
        add(box, cautionHead, 4);
        add(box, label(e.caution, 13, MUTED, false), 8);
        ScrollView sv = new ScrollView(this);
        sv.addView(box);
        String favLabel = favorites.contains(e.id) ? "Usuń z ulubionych" : "Dodaj do ulubionych";
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle(e.title)
            .setView(sv)
            .setPositiveButton("Pokaż dojazd", (d,w) -> openMap(e))
            .setNegativeButton(favLabel, (d,w) -> toggleFavorite(e));
        if (e.source != null && !e.source.isEmpty()) {
            builder.setNeutralButton("Źródło", (d,w) -> openUrl(e.source));
        }
        builder.show();
    }

    private void toggleFavorite(Entry e) {
        if (favorites.contains(e.id)) favorites.remove(e.id); else favorites.add(e.id);
        prefs.edit().putStringSet("favorites", new HashSet<>(favorites)).apply();
        render();
        Toast.makeText(this, favorites.contains(e.id) ? "Dodano do ulubionych" : "Usunięto z ulubionych", Toast.LENGTH_SHORT).show();
    }
    private void openMap(Entry e) {
        try {
            Uri uri = Uri.parse("geo:0,0?q="+Uri.encode(e.mapQuery));
            Intent i = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(i);
        } catch (Exception ex) {
            openUrl("https://www.google.com/maps/search/?api=1&query="+Uri.encode(e.mapQuery));
        }
    }
    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception ex) { Toast.makeText(this, "Nie można otworzyć linku.", Toast.LENGTH_SHORT).show(); }
    }

    @Override public void onBackPressed() {
        if (!"Wszystko".equals(selectedCategory) || !searchText.isEmpty()) {
            selectedCategory="Wszystko"; searchText=""; showHome();
        } else super.onBackPressed();
    }

    // Placeholder class prevents accidental dependency on third-party UI libraries.
    private static class GradientDrawableLike {}
}