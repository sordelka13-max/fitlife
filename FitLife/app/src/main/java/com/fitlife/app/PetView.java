package com.fitlife.app;
import android.content.Context; import android.graphics.*; import android.view.View; import android.animation.ValueAnimator; import android.view.animation.AccelerateDecelerateInterpolator;
public class PetView extends View {
 private final Paint p=new Paint(3); private String outfit="base"; private ValueAnimator bob;
 public PetView(Context c){super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
 public void setOutfit(String s){outfit=s;invalidate();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow(); bob=ValueAnimator.ofFloat(-3f,3f); bob.setDuration(1500); bob.setRepeatMode(ValueAnimator.REVERSE); bob.setRepeatCount(ValueAnimator.INFINITE); bob.setInterpolator(new AccelerateDecelerateInterpolator()); bob.addUpdateListener(a->setTranslationY((Float)a.getAnimatedValue())); bob.start();}
 @Override protected void onDetachedFromWindow(){if(bob!=null){bob.cancel();bob=null;} super.onDetachedFromWindow();}
 @Override protected void onDraw(Canvas c){ super.onDraw(c); float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2; c.save(); c.translate(cx,h*0.56f); float s=Math.min(w,h)/200f; c.scale(s,s);
 p.setColor(0x223CC9D9); p.setShadowLayer(8,0,5,0x553CC9D9); c.drawOval(-43,48,43,61,p); p.clearShadowLayer();
 p.setShader(new LinearGradient(-35,-50,35,55,0xFF9DEBFF,0xFF428DCA,Shader.TileMode.CLAMP)); c.drawRoundRect(-42,-48,42,50,31,31,p); p.setShader(null);
 p.setColor(0xFF24445F); c.drawRoundRect(-35,-39,35,42,25,25,p);
 p.setColor(0xFFFFFFFF); c.drawCircle(-15,-8,8,p); c.drawCircle(15,-8,8,p); p.setColor(0xFF14283D); c.drawCircle(-13,-7,3.5f,p); c.drawCircle(17,-7,3.5f,p);
 p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(0xFFFFFFFF); c.drawArc(-10,0,10,17,15,150,false,p); p.setStyle(Paint.Style.FILL);
 if(outfit.equals("rabbit")){
   // Full rabbit costume: long ears, soft fur body and a cabbage prop.
   p.setColor(0xFFB88A62); c.drawOval(-37,-103,-12,-35,p); c.drawOval(12,-103,37,-35,p);
   p.setColor(0xFFFFDCCB); c.drawOval(-30,-96,-19,-43,p); c.drawOval(19,-96,30,-43,p);
   p.setColor(0xFFB88A62); c.drawRoundRect(-43,-30,43,53,28,28,p);
   p.setColor(0xFFFFF1E8); c.drawOval(-22,8,22,43,p);
   p.setColor(0xFF65B95A); c.drawCircle(48,26,17,p); c.drawCircle(39,14,12,p); c.drawCircle(57,13,12,p);
   p.setColor(0xFF3C9948); p.setStrokeWidth(3); c.drawLine(48,12,48,38,p);
   p.setColor(0xFF2D2530); c.drawCircle(-14,-8,4,p); c.drawCircle(14,-8,4,p);
 } else if(outfit.equals("mell")){
   // Original meme streamer caricature, not a likeness of a real person.
   p.setColor(0xFF20232B); c.drawRoundRect(-44,-36,44,54,18,18,p);
   p.setColor(0xFF8A5CFF); c.drawRoundRect(-38,-31,38,28,14,14,p);
   p.setColor(0xFF171923); c.drawRoundRect(-34,-65,34,-35,12,12,p);
   p.setColor(0xFFFFD34D); c.drawRoundRect(-43,-49,-32,-17,5,5,p); c.drawRoundRect(32,-49,43,-17,5,5,p);
   p.setColor(0xFFFFFFFF); c.drawRoundRect(-21,-55,21,-45,4,4,p);
   p.setColor(0xFF20232B); c.drawArc(-23,-19,23,12,10,160,false,p);
   p.setColor(0xFFFFD34D); c.drawCircle(0,39,7,p);
 } else if(outfit.equals("streamer")){p.setColor(0xFFFFD34D); Path crown=new Path(); crown.moveTo(-28,-42); crown.lineTo(-22,-62); crown.lineTo(-4,-48); crown.lineTo(10,-66); crown.lineTo(25,-42); crown.close(); c.drawPath(crown,p);}
 else if(outfit.equals("cabbage")){p.setColor(0xFF65B95A); c.drawOval(-48,10,-29,49,p); c.drawOval(29,10,48,49,p); c.drawOval(-42,25,42,59,p); p.setColor(0xFF70C66B); c.drawCircle(0,-47,18,p); c.drawCircle(-12,-48,11,p); c.drawCircle(12,-48,11,p); p.setColor(0xFF3C9948); c.drawLine(0,-60,0,-35,p); c.drawLine(-26,31,-7,43,p); c.drawLine(26,31,7,43,p);}
 else if(outfit.equals("rock")){
 p.setColor(0xFF20232B); c.drawRoundRect(-39,-34,39,47,15,15,p);
 p.setColor(0xFF15171C); c.drawRoundRect(-34,-65,34,-35,13,13,p);
 p.setColor(0xFFEEEEEE); c.drawRoundRect(-29,-58,29,-43,7,7,p);
 p.setColor(0xFF20232B); c.drawRoundRect(-31,26,31,49,8,8,p);
 p.setColor(0xFFFFD34D); c.drawCircle(0,-67,5,p);
 }
 else if(outfit.equals("smaev")){
 p.setColor(0xFF202A3A); c.drawRoundRect(-43,-30,43,49,17,17,p);
 p.setColor(0xFF252B35); c.drawRoundRect(-36,-62,36,-35,10,10,p);
 p.setColor(0xFFEEEEEE); c.drawRoundRect(-30,-57,30,-43,6,6,p);
 p.setColor(0xFFDA3434); c.drawRoundRect(-6,-33,6,20,4,4,p);
 p.setColor(0xFF343C4A); c.drawRoundRect(-34,35,-5,51,5,5,p); c.drawRoundRect(5,35,34,51,5,5,p);
 }
 else if(outfit.equals("pixel")){p.setColor(0xFFB88BFF); c.drawRect(-25,-63,25,-47,p); p.setColor(0xFF6B46A6); c.drawRect(-18,-68,18,-60,p);}
 else if(outfit.equals("banana")){p.setColor(0xFFFFE34F); p.setStrokeWidth(9); p.setStrokeCap(Paint.Cap.ROUND); c.drawArc(-27,-74,27,-24,190,160,false,p);}
 else if(outfit.equals("toilet")){p.setColor(0xFFEAF5FF); c.drawRoundRect(-25,-66,25,-44,9,9,p); p.setColor(0xFF9AC7E8); c.drawOval(-20,-62,20,-51,p);}
 else if(outfit.equals("sigma")){p.setColor(0xFF202536); c.drawRect(-34,-23,34,-16,p); p.setColor(0xFF62D7FF); c.drawRect(-24,-17,-5,-12,p); c.drawRect(5,-17,24,-12,p);}
 else if(outfit.equals("frog")){p.setColor(0xFF65D66E); c.drawCircle(-24,-48,13,p); c.drawCircle(24,-48,13,p); p.setColor(0xFFFFFFFF); c.drawCircle(-24,-48,6,p); c.drawCircle(24,-48,6,p);}
 else if(outfit.equals("retro")){p.setColor(0xFFFF7AC8); c.drawRoundRect(-32,-66,32,-46,5,5,p); p.setColor(0xFF6B4BC3); c.drawRect(-25,-61,25,-51,p);}
 else if(outfit.equals("chef")){p.setColor(0xFFFFFFFF); c.drawRoundRect(-27,-59,27,-42,8,8,p); c.drawCircle(-15,-59,10,p); c.drawCircle(0,-65,12,p); c.drawCircle(15,-59,10,p);}
 else if(outfit.equals("space")){p.setColor(0xFFB6D9FF); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5); c.drawCircle(0,-8,43,p); p.setStyle(Paint.Style.FILL); p.setColor(0xFF6E8BFF); c.drawCircle(0,-8,36,p); p.setColor(0xFFFFFFFF); c.drawCircle(-13,-9,7,p); c.drawCircle(13,-9,7,p); }
 
 else if(outfit.equals("shrek")){
   // Полный костюм огра: зелёная голова, жилет, пояс и характерные ушки.
   p.setColor(0xFF6BAA45); c.drawRoundRect(-44,-48,44,55,29,29,p);
   p.setColor(0xFF8BCB62); c.drawOval(-42,-91,42,10,p);
   p.setColor(0xFF6BAA45); c.drawOval(-55,-72,-34,-49,p); c.drawOval(34,-72,55,-49,p);
   p.setColor(0xFFB5E58A); c.drawOval(-52,-69,-38,-57,p); c.drawOval(38,-69,52,-57,p);
   p.setColor(0xFF6A3D24); c.drawRoundRect(-43,3,43,55,13,13,p);
   p.setColor(0xFFB77A3E); Path vest=new Path(); vest.moveTo(-35,0); vest.lineTo(-8,7); vest.lineTo(0,50); vest.lineTo(-39,50); vest.close(); c.drawPath(vest,p);
   p.setColor(0xFFB77A3E); Path vest2=new Path(); vest2.moveTo(35,0); vest2.lineTo(8,7); vest2.lineTo(0,50); vest2.lineTo(39,50); vest2.close(); c.drawPath(vest2,p);
   p.setColor(0xFF26351F); c.drawCircle(-15,-20,5,p); c.drawCircle(15,-20,5,p);
 }
 else if(outfit.equals("cat")){
   p.setColor(0xFF5A5368); c.drawRoundRect(-44,-34,44,56,24,24,p);
   p.setColor(0xFF777084); Path ears=new Path(); ears.moveTo(-36,-35); ears.lineTo(-40,-77); ears.lineTo(-8,-48); ears.close(); c.drawPath(ears,p); ears.reset(); ears.moveTo(36,-35); ears.lineTo(40,-77); ears.lineTo(8,-48); ears.close(); c.drawPath(ears,p);
   p.setColor(0xFFFFB6D2); c.drawCircle(-15,-8,8,p); c.drawCircle(15,-8,8,p);
   p.setColor(0xFFFFFFFF); c.drawCircle(-15,-8,4,p); c.drawCircle(15,-8,4,p);
   p.setColor(0xFFFFB6D2); c.drawOval(-7,5,7,15,p);
   p.setColor(0xFFFFFFFF); c.drawOval(-22,15,22,42,p);
   p.setColor(0xFF30303A); p.setStrokeWidth(2); c.drawLine(-9,10,-37,4,p); c.drawLine(9,10,37,4,p);
 }
 else if(outfit.equals("noob")){
   p.setColor(0xFFFFD34D); c.drawRoundRect(-39,-80,39,-5,9,9,p);
   p.setColor(0xFF42B96B); c.drawRoundRect(-45,-5,45,43,8,8,p);
   p.setColor(0xFF3677D8); c.drawRect(-39,39,-7,57,p); c.drawRect(7,39,39,57,p);
   p.setColor(0xFFFFD34D); c.drawRoundRect(-53,0,-43,35,5,5,p); c.drawRoundRect(43,0,53,35,5,5,p);
   p.setColor(0xFF252525); c.drawCircle(-14,-49,5,p); c.drawCircle(14,-49,5,p);
   p.setStrokeWidth(3); c.drawLine(-12,-29,12,-29,p);
 }
 else if(outfit.equals("chicken")){
   p.setColor(0xFFFFF4D6); c.drawRoundRect(-45,-42,45,57,30,30,p);
   p.setColor(0xFFFFD34D); c.drawOval(-42,-83,42,7,p);
   p.setColor(0xFFE94B4B); c.drawCircle(0,-82,11,p); c.drawCircle(-12,-77,8,p); c.drawCircle(12,-77,8,p);
   p.setColor(0xFFFFA52E); Path beak=new Path(); beak.moveTo(-9,-35); beak.lineTo(9,-35); beak.lineTo(0,-22); beak.close(); c.drawPath(beak,p);
   p.setColor(0xFFFFFFFF); c.drawCircle(-16,-51,8,p); c.drawCircle(16,-51,8,p);
   p.setColor(0xFF242424); c.drawCircle(-14,-50,3,p); c.drawCircle(18,-50,3,p);
   p.setColor(0xFFFFA52E); c.drawOval(-29,49,-5,60,p); c.drawOval(5,49,29,60,p);
 }
 else if(outfit.equals("dino")){
   p.setColor(0xFF48A77A); c.drawRoundRect(-45,-36,45,57,25,25,p);
   p.setColor(0xFF65C994); Path spikes=new Path(); spikes.moveTo(-33,-38); for(int i=0;i<5;i++){spikes.lineTo(-30+i*15,-63-(i%2)*8);spikes.lineTo(-18+i*15,-38);} spikes.close(); c.drawPath(spikes,p);
   p.setColor(0xFFB8E8A0); c.drawOval(-24,0,24,46,p);
   p.setColor(0xFFFFFFFF); c.drawCircle(-15,-15,8,p); c.drawCircle(15,-15,8,p);
   p.setColor(0xFF26352C); c.drawCircle(-13,-14,3,p); c.drawCircle(17,-14,3,p);
   p.setColor(0xFF3B8D66); c.drawOval(-51,5,-36,42,p); c.drawOval(36,5,51,42,p);
 }
 else if(outfit.equals("pirate")){
   p.setColor(0xFF26334D); c.drawRoundRect(-44,-30,44,56,19,19,p);
   p.setColor(0xFFB77A3E); c.drawRoundRect(-44,9,44,56,12,12,p);
   p.setColor(0xFF202536); c.drawOval(-48,-82,48,-35,p); c.drawRoundRect(-48,-58,48,-40,7,7,p);
   p.setColor(0xFFFFD34D); c.drawCircle(0,-51,5,p);
   p.setColor(0xFF202536); c.drawCircle(-15,-12,9,p); p.setColor(0xFFFFFFFF); c.drawCircle(15,-12,8,p);
   p.setColor(0xFF252525); c.drawCircle(15,-12,3,p);
   p.setColor(0xFFFFFFFF); c.drawArc(-12,3,17,28,10,160,false,p);
   p.setColor(0xFFFFD34D); c.drawRoundRect(-9,28,9,39,4,4,p);
 }
 else if(outfit.equals("robot")){
   p.setColor(0xFF8796AA); c.drawRoundRect(-44,-44,44,56,15,15,p);
   p.setColor(0xFFB9C8D9); c.drawRoundRect(-39,-87,39,-14,14,14,p);
   p.setColor(0xFF263B54); c.drawRoundRect(-28,-68,28,-34,8,8,p);
   p.setColor(0xFF53E5FF); c.drawCircle(-13,-52,6,p); c.drawCircle(13,-52,6,p);
   p.setColor(0xFF52677F); c.drawRoundRect(-34,0,34,39,8,8,p);
   p.setColor(0xFF53E5FF); c.drawRoundRect(-12,8,12,29,5,5,p);
   p.setColor(0xFF8796AA); c.drawRect(-54,-29,-44,13,p); c.drawRect(44,-29,54,13,p);
   p.setColor(0xFFFFD34D); c.drawCircle(0,-96,6,p);
 }
 else if(outfit.equals("wizard")){
   p.setColor(0xFF4D3A83); c.drawRoundRect(-44,-25,44,57,18,18,p);
   p.setColor(0xFF34265F); Path hat=new Path(); hat.moveTo(-48,-50); hat.lineTo(0,-112); hat.lineTo(48,-50); hat.close(); c.drawPath(hat,p);
   p.setColor(0xFFFFD34D); c.drawCircle(0,-78,5,p); c.drawCircle(-21,-54,4,p); c.drawCircle(22,-58,4,p);
   p.setColor(0xFFFFFFFF); c.drawCircle(-15,-9,7,p); c.drawCircle(15,-9,7,p);
   p.setColor(0xFF25213B); c.drawCircle(-13,-8,3,p); c.drawCircle(17,-8,3,p);
   p.setColor(0xFFFFD34D); c.drawLine(28,-17,48,45,p); c.drawCircle(48,45,7,p);
 }
 else if(outfit.equals("racer")){
   p.setColor(0xFFE34D4D); c.drawRoundRect(-44,-30,44,56,18,18,p);
   p.setColor(0xFF252B38); c.drawRoundRect(-39,-86,39,-25,17,17,p);
   p.setColor(0xFF6BD9FF); c.drawRoundRect(-27,-74,27,-43,10,10,p);
   p.setColor(0xFFFFFFFF); c.drawRect(-8,-29,8,48,p);
   p.setColor(0xFFFFD34D); c.drawRoundRect(-49,25,-35,51,5,5,p); c.drawRoundRect(35,25,49,51,5,5,p);
   p.setColor(0xFF252B38); c.drawRoundRect(-33,48,-8,60,5,5,p); c.drawRoundRect(8,48,33,60,5,5,p);
 }
 c.restore(); }
}
