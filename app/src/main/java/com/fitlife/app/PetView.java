package com.fitlife.app;
import android.content.Context; import android.graphics.*; import android.view.View; import android.animation.ValueAnimator; import android.view.animation.AccelerateDecelerateInterpolator;
public class PetView extends View {
 private final Paint p=new Paint(3); private String outfit="base"; private ValueAnimator bob;
 public PetView(Context c){super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
 public void setOutfit(String s){outfit=s;invalidate();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow(); bob=ValueAnimator.ofFloat(-3f,3f); bob.setDuration(1500); bob.setRepeatMode(ValueAnimator.REVERSE); bob.setRepeatCount(ValueAnimator.INFINITE); bob.setInterpolator(new AccelerateDecelerateInterpolator()); bob.addUpdateListener(a->setTranslationY((Float)a.getAnimatedValue())); bob.start();}
 @Override protected void onDetachedFromWindow(){if(bob!=null){bob.cancel();bob=null;} super.onDetachedFromWindow();}
 @Override protected void onDraw(Canvas c){ super.onDraw(c); float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2; c.save(); c.translate(cx,cy); float s=Math.min(w,h)/150f; c.scale(s,s);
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
 c.restore(); }
}
