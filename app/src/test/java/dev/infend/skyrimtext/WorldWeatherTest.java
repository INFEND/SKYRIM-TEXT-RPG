package dev.infend.skyrimtext;

import org.junit.Test;
import static org.junit.Assert.*;

public class WorldWeatherTest {
    @Test public void sameGameStateIsStable(){
        WorldWeather a=WorldWeather.at(0,"Вайтран",12,14);
        WorldWeather b=WorldWeather.at(0,"Вайтран",12,14);
        assertEquals(a.weather,b.weather);
        assertEquals(a.temperature,b.temperature);
        assertEquals("14:00",a.time());
    }
    @Test public void calendarRollsAcrossMonthsAndYears(){
        assertEquals("17 Последнего зерна, 4Э 201",WorldWeather.date(1));
        assertEquals("31 Последнего зерна, 4Э 201",WorldWeather.date(15));
        assertEquals("1 Огня очага, 4Э 201",WorldWeather.date(16));
        assertEquals("31 Вечерней звезды, 4Э 201",WorldWeather.date(137));
        assertEquals("1 Утренней звезды, 4Э 202",WorldWeather.date(138));
        assertEquals("14:37",WorldWeather.at(0,"Вайтран",1,14).time(37));
    }
    @Test public void weatherChangesOutsideSixHourBoundaries(){
        boolean changed=false;
        for(int d=1;d<=20;d++)for(int h=1;h<24;h++)
            if(h%6!=0&&!WorldWeather.at(8,"Морфал",d,h).weather.equals(
                WorldWeather.at(8,"Морфал",d,h-1).weather))changed=true;
        assertTrue(changed);
    }
    @Test public void mountainIsColderAndNightUsesMoon(){
        WorldWeather warm=WorldWeather.at(0,"Вайтран",1,2);
        WorldWeather cold=WorldWeather.at(0,"Высокий Хротгар",1,2);
        assertTrue(cold.temperature<warm.temperature);
        assertEquals("moon",warm.timeGlyph());
        assertEquals("sun",WorldWeather.at(0,"Вайтран",1,12).timeGlyph());
        assertEquals("Под землёй",WorldWeather.at(0,"Чёрный Предел",1,12).weather);
    }
}
