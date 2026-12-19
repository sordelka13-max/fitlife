package com.fitlife.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Nav {
    static final String[] LB={"Главная","Питание","Зал","Сон","Ещё"};
    public static View wrap(final Activity a, View content, final int tab) {
        Ui.load(a);
        FrameLayout frame = new FrameLayout(a);
        LinearLayout page = new LinearLayout(a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(content,new LinearLayout.LayoutParams(-1,0,1));

        // Telegram-inspired floating bottom navigation.
        LinearLayout bar=new LinearLayout(a);
        bar.setGravity(Gravity.CENTER);
        bar.setBackground(Ui.shape(a,Ui.CARD,28,Ui.STROKE));
        bar.setPadding(Ui.dp(a,7),Ui.dp(a,7),Ui.dp(a,7),Ui.dp(a,7));
        bar.setElevation(Ui.dp(a,12));
        for(int i=0;i<5;i++){
            final int k=i; boolean on=i==tab;
            LinearLayout item=new LinearLayout(a);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            String[] glyphs={"🏠","🥗","🏋️","🌙","✨"};
            TextView icon=Ui.label(a,glyphs[i],27,Ui.WHITE,true);
            icon.setGravity(Gravity.CENTER);
            item.addView(icon,new LinearLayout.LayoutParams(Ui.dp(a,42),Ui.dp(a,36)));
            TextView label=Ui.label(a,LB[i],10,on?Ui.ACCENT:Ui.DIM,on);
            label.setPadding(0,Ui.dp(a,3),0,0); item.addView(label);
            item.setPadding(Ui.dp(a,8),Ui.dp(a,5),Ui.dp(a,8),Ui.dp(a,5));
            if(on)item.setBackground(Ui.shape(a,Ui.SOFT,20));
            Ui.press(item);
            bar.addView(item,new LinearLayout.LayoutParams(0,-2,1));
            item.setOnClickListener(v->go(a,k,tab));
        }
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);
        bp.setMargins(Ui.dp(a,12),Ui.dp(a,4),Ui.dp(a,12),Ui.dp(a,8));
        page.addView(bar,bp);
        frame.addView(page,new FrameLayout.LayoutParams(-1,-1));

        // Floating companion, not a destination/tab. Tap it to open the pet wardrobe.
        LinearLayout buddy=new LinearLayout(a);
        buddy.setGravity(Gravity.CENTER_VERTICAL);
        buddy.setPadding(Ui.dp(a,5),Ui.dp(a,5),Ui.dp(a,10),Ui.dp(a,5));
        buddy.setBackground(Ui.shape(a,Ui.CARD,28,Ui.STROKE));
        buddy.setElevation(Ui.dp(a,14));
        PetView pet=new PetView(a); pet.setOutfit(PetStore.outfit(a));
        buddy.addView(pet,new LinearLayout.LayoutParams(Ui.dp(a,48),Ui.dp(a,48)));
        LinearLayout bubble=new LinearLayout(a); bubble.setOrientation(LinearLayout.VERTICAL);
        String nm=PetStore.petName(a);
        bubble.addView(Ui.label(a,nm,11,Ui.WHITE,true));
        bubble.addView(Ui.label(a,PetStore.randomLine(a),10,Ui.DIM,false));
        buddy.addView(bubble);
        FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);
        fp.setMargins(0,0,Ui.dp(a,14),Ui.dp(a,78));
        frame.addView(buddy,fp);
        buddy.setOnClickListener(v->{PetStore.say(a,"Пойдём выбирать мне новый прикид!");a.startActivity(new Intent(a,PetActivity.class));});
        return frame;
    }
    static void go(Activity a,int i,int cur){if(i==cur)return;Class<?> c=i==0?HomeActivity.class:i==1?com.fitlife.app.food.MainActivity.class:i==2?com.fitlife.app.lift.MainActivity.class:i==3?com.fitlife.app.food.SleepActivity.class:MoreActivity.class;a.startActivity(new Intent(a,c).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK));a.overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);}
    static class Icon extends View {
        Paint p=new Paint(3); int type,color;
        Icon(Activity a,int t,int c){super(a);type=t;color=c;}
        protected void onDraw(Canvas c){
            super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f;
            p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Ui.dp(getContext(),2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            Path q=new Path();
            switch(type){
                case 0:q.moveTo(x-10,y);q.lineTo(x,y-9);q.lineTo(x+10,y);q.lineTo(x+7,y);q.lineTo(x+7,y+9);q.lineTo(x+2,y+9);q.lineTo(x+2,y+3);q.lineTo(x-2,y+3);q.lineTo(x-2,y+9);q.lineTo(x-7,y+9);q.lineTo(x-7,y);c.drawPath(q,p);break;
                case 1:c.drawCircle(x,y,8,p);c.drawArc(x-8,y-8,x+8,y+8,210,120,false,p);c.drawLine(x,y-7,x+5,y+1,p);break;
                case 2:c.drawRoundRect(x-9,y-10,x+9,y+10,3,3,p);c.drawLine(x-5,y-4,x+5,y-4,p);c.drawLine(x-5,y,x+5,y,p);c.drawLine(x-5,y+4,x+3,y+4,p);break;
                case 3:c.drawCircle(x,y,9,p);c.drawLine(x,y,x,y-5,p);c.drawLine(x,y,x+5,y+3,p);break;
                default:c.drawCircle(x,y,8,p);c.drawCircle(x,y,3,p);c.drawLine(x-12,y-9,x-7,y-5,p);c.drawLine(x+12,y-9,x+7,y-5,p);break;
            }
            p.setStyle(Paint.Style.FILL);
        }
    }
}
