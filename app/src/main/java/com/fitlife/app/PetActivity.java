package com.fitlife.app;
import android.app.Activity; import android.os.Bundle; import android.graphics.Color; import android.view.Gravity; import android.widget.*;
public class PetActivity extends Activity {
 private LinearLayout root; private TextView balance, speech; private PetView pet;
 private static final String[][] ITEMS={{"base","Классика","0"},{"streamer","Мелстрой — мемный стиль","120"},{"cabbage","Патрик-капусточка","180"},{"pixel","Пиксельный босс","90"}};
 @Override protected void onCreate(Bundle b){super.onCreate(b); Ui.init(this); ScrollView sc=new ScrollView(this); root=Ui.page(this); sc.addView(root);
 root.addView(Ui.label(this,"Твой серийчик",27,Ui.WHITE,true)); root.addView(Ui.label(this,"Он рядом на каждом экране и радуется твоему прогрессу",13,Ui.DIM,false),Ui.lp(this,4));
 LinearLayout hero=Ui.card(this); hero.setGravity(Gravity.CENTER); pet=new PetView(this); hero.addView(pet,new LinearLayout.LayoutParams(Ui.dp(this,150),Ui.dp(this,150))); speech=Ui.label(this,PetStore.mood(this),16,Ui.WHITE,true); speech.setGravity(Gravity.CENTER); hero.addView(speech,Ui.lp(this,8)); balance=Ui.label(this,"Монеты: "+PetStore.coins(this)+" ◈",18,Ui.ACCENT,true); hero.addView(balance,Ui.lp(this,8)); root.addView(hero,Ui.lp(this,16));
 root.addView(Ui.label(this,"Гардероб",20,Ui.WHITE,true),Ui.lp(this,22));
 for(String[] it:ITEMS){ final String id=it[0]; int cost=Integer.parseInt(it[2]); LinearLayout card=Ui.card(this); card.setOrientation(LinearLayout.HORIZONTAL); card.setGravity(Gravity.CENTER_VERTICAL); LinearLayout txt=new LinearLayout(this); txt.setOrientation(LinearLayout.VERTICAL); txt.addView(Ui.label(this,it[1],15,Ui.WHITE,true)); txt.addView(Ui.label(this,cost==0?"Бесплатно":cost+" монет",12,Ui.DIM,false)); card.addView(txt,new LinearLayout.LayoutParams(0,-2,1)); String label=PetStore.owned(this,id)?(PetStore.outfit(this).equals(id)?"Надет":"Надеть"):(cost+" ◈"); Button btn=Ui.small(this,label,Ui.ACCENT,Color.BLACK); card.addView(btn); btn.setOnClickListener(v->{if(PetStore.owned(this,id))PetStore.equip(this,id);else if(!PetStore.buy(this,id,cost))Toast.makeText(this,"Не хватает монет — заработай их за личные рекорды",Toast.LENGTH_SHORT).show(); refresh();}); root.addView(card,Ui.lp(this,9)); }
 root.addView(Ui.label(this,"Монеты начисляются за новые личные рекорды в упражнениях: 25 монет за каждый рекорд в завершённой тренировке.",12,Ui.DIM,false),Ui.lp(this,16));
 setContentView(Nav.wrap(this,sc,4)); refresh(); }
 private void refresh(){pet.setOutfit(PetStore.outfit(this)); speech.setText(PetStore.mood(this)); balance.setText("Монеты: "+PetStore.coins(this)+" ◈");}
}
