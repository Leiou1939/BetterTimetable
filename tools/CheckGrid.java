import java.lang.reflect.*;
class CheckGrid {
 public static void main(String[] args)throws Exception{
   var cl=Class.forName("com.liangyuchen.timetable.ui.WeekGridKt");
   var grid=cl.getMethod("gridMetrics-D5KLDUw",float.class,int.class);
   var row=cl.getMethod("rowHeightFor-D5KLDUw",float.class,int.class);
   for(int days:new int[]{5,7})for(float width:new float[]{250,280,320,360,412,600}){
    var g=grid.invoke(null,width,days);var type=g.getClass();
    float time=(Float)type.getMethod("getTimeCol-D9Ej5fM").invoke(g);
    float day=(Float)type.getMethod("getDayCol-D9Ej5fM").invoke(g);
    float actual=(Float)type.getMethod("getGridWidth-D9Ej5fM").invoke(g);
    boolean fits=(Boolean)type.getMethod("getFits").invoke(g);
    if(day<34||Math.abs(actual-day*days)>0.02||fits!=(time+actual<=width+0.02)||fits&&Math.abs(time+actual-width)>0.02)throw new AssertionError(g);
    System.out.printf("%d days, %.0fdp: %.1f per day, %s%n",days,width,day,fits?"fits":"scroll");
   }
   for(int periods:new int[]{5,10,12,14})for(float height:new float[]{400,500,600,800}){
    float h=(Float)row.invoke(null,height,periods);
    if(h<44||h>150)throw new AssertionError(h);
   }
   System.out.println("PASS: grid width, scroll threshold, row heights");
 }
}
