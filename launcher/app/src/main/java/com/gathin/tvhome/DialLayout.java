package com.gathin.tvhome;

import android.graphics.*;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import static com.gathin.tvhome.DialTheme.*;

/** All placements use the same 960 x 540 TV safe-area coordinate space. */
final class DialLayout {
    private final FrameLayout root;
    private final DialTheme theme;
    private TextView title;
    private float x, y;
    private static final int BROWN = 0xff451c0d, MINT = 0xff70ff95;

    DialLayout(FrameLayout root, DialTheme theme, RecyclerView grid) {
        this.root = root;
        this.theme = theme;
        LinearLayout tools = root.findViewById(R.id.topButtons);
        ViewGroup wrapper = (ViewGroup)grid.getParent();
        ((View)wrapper.getParent()).setVisibility(View.GONE);
        ((ViewGroup)tools.getParent()).removeView(tools);
        wrapper.removeView(grid);
        grid.setPadding(0,0,0,0);
        grid.setClipChildren(true);
        grid.setClipToPadding(true);
        int color = theme == SEVENTIES ? BROWN : theme == TERMINAL ? MINT : theme==NINETIES ? Color.BLACK : Color.WHITE;
        int font = theme == SEVENTIES ? R.font.caprasimo :
                theme == TERMINAL || theme == NINETIES ? R.font.vt323 : R.font.outfit_medium;
        int gx=32, gy=142, gw=896, gh=200;
        switch (theme) {
            case SEVENTIES:
                text("Channels", 76,font,BROWN,32,12,570,103);
                gx=24; gy=137; gw=460; gh=300;
                break;
            case TERMINAL:
                text("DIAL / HOME",42,font,MINT,36,9,480,57);
                box(28,82,454,358,0xff001608,MINT);
                box(495,82,437,358,Color.BLACK,MINT);
                ImageView art = new ImageView(root.getContext());
                art.setImageResource(R.drawable.dial_headphones);
                art.setScaleType(ImageView.ScaleType.CENTER_CROP);
                place(art,500,87,427,348);
                text("↑ ↓  NAVIGATE      [OK]  OPEN      HOLD OK  OPTIONS",28,font,MINT,36,457,892,54);
                gx=34; gy=91; gw=442; gh=340;
                break;
            case EIGHTIES:
                title=text("",86,R.font.kalam,Color.WHITE,35,57,430,174);
                title.setRotation(-7);
                title.setAutoSizeTextTypeUniformWithConfiguration(34,86,2,TypedValue.COMPLEX_UNIT_DIP);
                title.setShadowLayer(9,2,5,0xffff0088);
                gx=28; gy=418; gw=904; gh=105;
                break;
            case NINETIES:
                box(109,74,752,406,0xff282828,0xff282828);
                box(101,66,752,406,0xffc5c5c5,Color.WHITE);
                box(110,75,734,52,0xff040688,0xff040688);
                text("Applications",39,font,Color.WHITE,125,74,580,52);
                box(112,137,730,323,0xffc5c5c5,0xff787878);
                gx=117; gy=141; gw=720; gh=314;
                break;
            case WAVE:
                gx=360; gy=213; gw=530; gh=290;
                break;
            case BLUE:
                gx=38; gy=140; gw=884; gh=215;
                title=text("",54,font,Color.WHITE,46,355,850,86);
                title.setTypeface(Typeface.create("sans-serif-light",0));
                break;
            case CINEMA:
                text("Apps",26,font,Color.WHITE,48,23,165,44).setPaintFlags(Paint.UNDERLINE_TEXT_FLAG|Paint.ANTI_ALIAS_FLAG);
                gx=43; gy=111; gw=500; gh=84;
                title=text("",66,font,Color.WHITE,48,220,592,110);
                title.setTypeface(Typeface.create("sans-serif-black",0));
                title.setShadowLayer(8,0,2,Color.BLACK);
                TextView open=text("OK   Open",19,font,Color.BLACK,50,361,133,42);
                open.setGravity(Gravity.CENTER);
                open.setBackground(shape(Color.WHITE,0,0,80));
                break;
            default: break;
        }
        place(grid,gx,gy,gw,gh);
        TextClock clock = new TextClock(root.getContext());
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTypeface(root.getResources().getFont(font));
        clock.setTextColor(color);
        if (color==Color.WHITE) clock.setShadowLayer(6,1,1,Color.BLACK);
        if (theme==NINETIES) clock.setBackgroundColor(0xff00c7b7);
        clock.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
        place(clock,theme == WAVE || theme == BLUE ? 808 : 605,10,110,55,theme == TERMINAL || theme == NINETIES ? 36 : 26);
        tools.setGravity(Gravity.CENTER);
        for (int i=0;i<tools.getChildCount();i++) {
            View child=tools.getChildAt(i);
            if (!(child instanceof TextView)) continue;
            TextView button=(TextView)child;
            if (button.getContentDescription()==null) button.setContentDescription(button.getText());
            button.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(color));
            button.setBackgroundResource(android.R.drawable.list_selector_background);
            int size = theme==WAVE ? 48 : theme==BLUE ? 36 : 27;
            float density=root.getResources().getDisplayMetrics().density;
            int d=Math.round(size*density);
            for (Drawable icon:button.getCompoundDrawablesRelative()) if (icon!=null) icon.setBounds(0,0,d,d);
            button.setPadding(0,0,0,0);
            button.setGravity(Gravity.CENTER);
            int width = Math.round((theme==WAVE ? 122 : theme==BLUE ? 96 : 47)*density);
            button.setLayoutParams(new LinearLayout.LayoutParams(width, -1));
            button.setMinimumWidth(0);
            View.OnFocusChangeListener old = button.getOnFocusChangeListener();
            button.setOnFocusChangeListener((v,focused)->{
                if (old!=null) old.onFocusChange(v,focused);
                v.setScaleX(focused ? 1.14f : 1f); v.setScaleY(focused ? 1.14f : 1f);
                v.setBackground(shape(focused ? 0x60778899 : 0,focused ? color : 0,4,18));
            });
        }
        if (theme==WAVE) place(tools,90,93,780,79);
        else if (theme==BLUE) place(tools,26,20,620,60);
        else place(tools,718,10,228,55);
    }

    void select(String label) {
        if (title!=null) title.setText(theme==EIGHTIES ? label.toUpperCase(java.util.Locale.getDefault()) : label);
    }

    private void place(View view,int left,int top,int width,int height) {
        place(view,left,top,width,height,0);
    }
    private void place(View view,int left,int top,int width,int height,int size) {
        android.util.DisplayMetrics dm=root.getResources().getDisplayMetrics();
        root.addView(view,new FrameLayout.LayoutParams(Math.round(width*dm.widthPixels/960f),Math.round(height*dm.heightPixels/540f)));
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if (r-l==or-ol && b-t==ob-ot) return;
            x=(r-l)/960f; y=(b-t)/540f;
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.round(width*x),Math.round(height*y));
            lp.leftMargin=Math.round(left*x); lp.topMargin=Math.round(top*y);
            view.setLayoutParams(lp);
            if (size>0) ((TextView)view).setTextSize(TypedValue.COMPLEX_UNIT_PX,size*y);
        });
    }
    private TextView text(String value,int size,int font,int color,int left,int top,int width,int height) {
        TextView v=new TextView(root.getContext());
        v.setText(value);
        v.setTypeface(root.getResources().getFont(font));
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setSingleLine();
        v.setEllipsize(TextUtils.TruncateAt.END);
        v.setIncludeFontPadding(false);
        place(v,left,top,width,height,size);
        return v;
    }
    private void box(int left,int top,int width,int height,int fill,int stroke) {
        View panel=new View(root.getContext());
        panel.setBackground(shape(fill,stroke,4,0));
        place(panel,left,top,width,height);
    }
    static GradientDrawable shape(int fill,int stroke,int line,int radius) {
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(fill);
        bg.setStroke(line,stroke);
        bg.setCornerRadius(radius);
        return bg;
    }
}
