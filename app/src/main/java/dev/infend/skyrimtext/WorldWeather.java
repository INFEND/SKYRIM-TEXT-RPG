package dev.infend.skyrimtext;

import java.util.Locale;

/** Save-stable, offline Tamriel calendar and regional weather simulation. */
public final class WorldWeather {
    private static final String[] MONTHS={"Утренней звезды","Восхода солнца","Первого зерна","Руки дождя","Второго зерна","Середины года","Высокого солнца","Последнего зерна","Огня очага","Начала морозов","Заката солнца","Вечерней звезды"};
    private static final int[] LENGTHS={31,28,31,30,31,30,31,31,30,31,30,31};
    private static final int[] BASE={9,11,-4,5,7,10,-12,-8,3,1};
    private static final int[] WET={30,42,45,43,23,48,60,55,60,35};
    private static final int START_OFFSET=228; // 17 Last Seed, 4E 201 (zero-based).
    public final int hour,temperature;
    public final String weather,glyph;
    private WorldWeather(int hour,int temperature,String weather,String glyph){
        this.hour=hour;this.temperature=temperature;this.weather=weather;this.glyph=glyph;
    }
    private static long calendarDay(int day){return START_OFFSET+Math.max(1L,day)-1;}
    public static String date(int day){
        long total=calendarDay(day);int n=(int)(total%365),month=0;
        while(n>=LENGTHS[month])n-=LENGTHS[month++];
        return (n+1)+" "+MONTHS[month]+", 4Э "+(201+total/365);
    }
    private static int hash(long slot,int region,int salt){
        long z=slot*0x9E3779B97F4A7C15L+(region+1L)*0xBF58476D1CE4E5B9L+salt;
        z=(z^(z>>>30))*0xBF58476D1CE4E5B9L;
        z=(z^(z>>>27))*0x94D049BB133111EBL;z^=z>>>31;
        return (int)Math.floorMod(z,100L);
    }
    private static long boundary(long slot,int region){return slot*6+hash(slot,region,91)%5-2;}
    public static WorldWeather at(int region,String location,int day,int hour){
        int r=Math.max(0,Math.min(BASE.length-1,region)),h=Math.max(0,Math.min(23,hour));
        String place=location==null?"":location.toLowerCase(Locale.ROOT).replace('ё','е');
        boolean peak=place.contains("хротгар")||place.contains("глотка мира");
        boolean underground=place.contains("черный предел")||place.contains("пещер")||place.contains("шахт")||place.contains("катакомб");
        if(underground)return new WorldWeather(h,5,"Под землёй","cave");
        int base=peak?-17:BASE[r];
        long absolute=(Math.max(1L,day)-1)*24+h,slot=Math.floorDiv(absolute,6);
        while(absolute<boundary(slot,r))slot--;
        while(absolute>=boundary(slot+1,r))slot++;
        int seed=hash(slot,r,17),wet=WET[r],cloud=29;
        double season=7*Math.cos((calendarDay(day)%365-198)*2*Math.PI/365.0);
        double fraction=(double)(absolute-boundary(slot,r))/(boundary(slot+1,r)-boundary(slot,r));
        double anomaly=(hash(slot,r,47)%7-3)*(1-fraction)+(hash(slot+1,r,47)%7-3)*fraction;
        int t=base+(int)Math.round(season+4*Math.cos((h-14)*Math.PI/12.0)+anomaly);
        if(r==9&&!place.contains("скаал")&&!place.contains("белый хребет")&&seed>=90)
            return new WorldWeather(h,t,"Пепельная буря","fog");
        if(seed<100-wet-cloud)return new WorldWeather(h,t,"Ясно",h<6||h>=21?"moon":"sun");
        if(seed<100-wet)return new WorldWeather(h,t,"Облачно","cloud");
        if(t<=0)return new WorldWeather(h,t-2,seed>=91?"Метель":"Снег",seed>=91?"blizzard":"snow");
        if((r==8||r==3||r==1)&&seed<100-wet+wet/3)return new WorldWeather(h,t,"Туман","fog");
        if(t>=8&&seed>=94)return new WorldWeather(h,t-3,"Гроза","storm");
        return new WorldWeather(h,t-2,"Дождь","rain");
    }
    public String time(){return time(0);}
    public String time(int minute){return String.format(Locale.ROOT,"%02d:%02d",hour,Math.max(0,Math.min(59,minute)));}
    public String timeGlyph(){return hour<5||hour>=21?"moon":hour<8?"sunrise":hour>=17?"sunset":"sun";}
    public String formattedTemperature(){return (temperature>0?"+":"")+temperature+" °C";}
}
