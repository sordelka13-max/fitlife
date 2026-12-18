package com.fitlife.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Nav {
    static final String[] LB={"Сегодня","Питание","Зал","Сон","Ещё"};
    static final int[] ICON={0,1,2,3,4};
    public static View wrap(final Activity a, View content, final int tab) {
        Ui.load(a); LinearLayout root=new LinearLayout(a); root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout petBar=new LinearLayout(a); petBar.setGravity(Gravity.CENTER_VERTICAL); petBar.setPadding(Ui.dp(a,12),Ui.dp(a,5),Ui.dp(a,12),Ui.dp(a,5)); petBar.setBackground(Ui.shape(a,Ui.CARD,18,Ui.STROKE));
        PetView mascot=new PetView(a); mascot.setOutfit(PetStore.outfit(a)); petBar.addView(mascot,new LinearLayout.LayoutParams(Ui.dp(a,42),Ui.dp(a,42)));
        LinearLayout words=new LinearLayout(a); words.setOrientation(LinearLayout.VERTICAL); words.setPadding(Ui.dp(a,10),0,0,0);
        words.addView(Ui.label(a,"Серийчик",12,Ui.WHITE,true));
        String[] lines={"Я слежу за твоим прогрессом!","Вода и еда — сила!","Покажи железу кто тут главный!","Отдых тоже часть прогресса.","Заглянем за новым образом?"};
        words.addView(Ui.label(a,lines[Math.max(0,Math.min(4,tab))],11,Ui.DIM,false)); petBar.addView(words,new LinearLayout.LayoutParams(0,-2,1));
        TextView coins=Ui.label(a,"✦  "+PetStore.coins(a),15,0xFFFFD76A,true); coins.setBackground(Ui.shape(a,0xFF343044,16)); coins.setPadding(Ui.dp(a,12),Ui.dp(a,7),Ui.dp(a,12),Ui.dp(a,7)); petBar.addView(coins);
        petBar.setOnClickListener(v->{PetStore.say(a,"Эй! Не забудь забрать мне новый скин!");a.startActivity(new Intent(a,PetActivity.class));}); root.addView(petBar,new LinearLayout.LayoutParams(-1,-2));
        root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar=new LinearLayout(a); bar.setGravity(Gravity.CENTER); bar.setBackground(Ui.shape(a,Ui.CARD,22,Ui.STROKE)); bar.setPadding(Ui.dp(a,5),Ui.dp(a,7),Ui.dp(a,5),Ui.dp(a,7)); bar.setElevation(Ui.dp(a,10));
        for(int i=0;i<5;i++){final int k=i; boolean on=i==tab; LinearLayout item=new LinearLayout(a); item.setOrientation(LinearLayout.VERTICAL); item.setGravity(Gravity.CENTER); Icon icon=new Icon(a,i,on?Ui.ACCENT:Ui.DIM); item.addView(icon,new LinearLayout.LayoutParams(Ui.dp(a,27),Ui.dp(a,25))); TextView label=Ui.label(a,LB[i],10,on?Ui.ACCENT:Ui.DIM,on); label.setPadding(0,Ui.dp(a,3),0,0); item.addView(label); item.setPadding(Ui.dp(a,7),Ui.dp(a,4),Ui.dp(a,7),Ui.dp(a,4)); if(on)item.setBackground(Ui.shape(a,Ui.SOFT,15)); Ui.press(item); bar.addView(item,new LinearLayout.LayoutParams(0,-2,1)); item.setOnClickListener(v->go(a,k,tab)); }
        root.addView(bar,new LinearLayout.LayoutParams(-1,-2)); return root;
    }
    static void go(Activity a,int i,int cur){if(i==cur)return;Class<?> c=i==0?HomeActivity.class:i==1?com.fitlife.app.food.MainActivity.class:i==2?com.fitlife.app.lift.MainActivity.class:i==3?com.fitlife.app.food.SleepActivity.class:MoreActivity.class;a.startActivity(new Intent(a,c).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK));a.overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);}
    static class Icon extends View { Paint p=new Paint(3); int type,color; Icon(Activity a,int t,int c){super(a);type=t;color=c;} protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),x=w/2,y=h/2;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Ui.dp(getContext(),2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);Path q=new Path();switch(type){case 0:q.moveTo(x-9,y);q.lineTo(x,y-9);q.lineTo(x+9,y);q.lineTo(x+7,y);q.lineTo(x+7,y+9);q.lineTo(x+2,y+9);q.lineTo(x+2,y+3);q.lineTo(x-2,y+3);q.lineTo(x-2,y+9);q.lineTo(x-7,y+9);q.lineTo(x-7,y);break;case 1:c.drawCircle(x,y,8,p);c.drawArc(x-8,y-8,x+8,y+8,210,120,false,p);c.drawLine(x,y-7,x+5,y+1,p);break;case 2:c.drawRoundRect(x-9,y-10,x+9,y+10,3,3,p);c.drawLine(x-5,y-4,x+5,y-4,p);c.drawLine(x-5,y,x+5,y,p);c.drawLine(x-5,y+4,x+3,y+4,p);break;case 3:c.drawCircle(x,y,9,p);c.drawLine(x,y,x,y-5,p);c.drawLine(x,y,x+5,y+3,p);break;default:q.moveTo(x-9,y-4);q.lineTo(x+9,y-4);q.moveTo(x-9,y+1);q.lineTo(x+9,y+1);q.moveTo(x-9,y+6);q.lineTo(x+9,y+6);break;}if(type==0)c.drawPath(q,p);p.setStyle(Paint.Style.FILL);}}
}
