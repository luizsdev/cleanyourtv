package com.gathin.tvhome;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import static com.gathin.tvhome.DialTheme.*;

/** A real focusable card in the existing RecyclerView, including long-press and reorder. */
final class DialTile {
    final DialTheme theme;
    final AppAdapter.Holder holder;
    final float unit;
    private static final int GREEN=0xff70ff95;

    DialTile(DialTheme theme, AppAdapter.Holder h, int width, int height, int columns) {
        this.theme=theme;
        holder=h;
        unit=h.itemView.getResources().getDisplayMetrics().heightPixels/540f;
        int rows=theme==NINETIES ? 2 : theme==TERMINAL ? 5 : theme==SEVENTIES || theme==WAVE ? 4 : 1;
        int w=width/columns, H=height/rows;
        h.itemView.setLayoutParams(new androidx.recyclerview.widget.RecyclerView.LayoutParams(w,H));
        h.itemView.setPadding(0,0,0,0);
        h.card.setLayoutParams(new FrameLayout.LayoutParams(w-px(8),H-px(6),Gravity.CENTER));
        h.card.setClipToOutline(false);
        h.card.setDefaultFocusHighlightEnabled(false);
        h.label.setIncludeFontPadding(false);
        h.label.setSingleLine(true);
        h.label.setPadding(0,0,0,0);
        int font=theme==SEVENTIES ? R.font.caprasimo : theme==NINETIES || theme==TERMINAL ? R.font.vt323 : R.font.outfit_medium;
        h.label.setTypeface(h.card.getResources().getFont(font));
        h.label.setGravity(Gravity.CENTER);
        h.label.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
        if (theme==SEVENTIES || theme==WAVE || theme==TERMINAL) {
            h.label.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
            h.label.setPadding(px(theme==WAVE ? 71 : 17),0,px(9),0);
        } else if (theme==NINETIES || theme==BLUE) {
            h.label.setLayoutParams(new FrameLayout.LayoutParams(-1,px(42),Gravity.BOTTOM));
        } else if (theme==EIGHTIES) {
            h.label.setPadding(px(55),0,px(6),0);
        }
        int side=theme==NINETIES ? 78 : theme==CINEMA ? 58 : theme==BLUE ? 108 : 38;
        FrameLayout.LayoutParams icon=new FrameLayout.LayoutParams(px(side),px(side),Gravity.CENTER);
        if (theme==WAVE || theme==EIGHTIES) {
            icon.gravity=Gravity.LEFT|Gravity.CENTER_VERTICAL;
            icon.leftMargin=px(12);
        } else if (theme==NINETIES || theme==BLUE) icon.bottomMargin=px(35);
        h.icon.setLayoutParams(icon);
        View.OnFocusChangeListener old=h.card.getOnFocusChangeListener();
        h.card.setOnFocusChangeListener((v,focused)->{
            old.onFocusChange(v,focused);
            focus(focused);
        });
    }

    private int px(int n) { return Math.round(n*unit); }
    void bind(AppAdapter.Entry e,int position) {
        AppAdapter.Holder h=holder;
        h.card.setContentDescription(e.name);
        h.name.setVisibility(View.GONE);
        h.banner.setVisibility(View.GONE);
        h.icon.setVisibility(View.GONE);
        h.label.setVisibility(View.VISIBLE);
        h.card.setScaleX(1); h.card.setScaleY(1);
        boolean number=theme==SEVENTIES || theme==TERMINAL;
        h.label.setText(number ? String.format(java.util.Locale.ROOT,"%02d  %s",position+1,e.label) : e.label);
        if (!number) {
            if (theme==EIGHTIES && e.banner!=null) {
                h.banner.setVisibility(View.VISIBLE);
                h.label.setVisibility(View.GONE);
                h.banner.setScaleType(ImageView.ScaleType.FIT_CENTER);
            } else {
                h.icon.setImageDrawable(e.icon!=null ? e.icon : e.banner);
                h.icon.setVisibility(View.VISIBLE);
                if (theme==CINEMA || theme==BLUE) h.label.setVisibility(View.GONE);
            }
        }
        focus(h.card.isFocused());
    }

    private void focus(boolean active) {
        int ink=Color.WHITE, fill=0, rim=0, radius=0, size=22;
        switch (theme) {
            case SEVENTIES:
                size=41; radius=10; ink=active ? 0xfffff0cb : 0xff421907;
                fill=active ? 0xffc44208 : 0;
                break;
            case TERMINAL:
                size=39; ink=active ? Color.BLACK : GREEN;
                fill=active ? GREEN : 0;
                break;
            case NINETIES:
                size=30; ink=active ? Color.WHITE : Color.BLACK;
                fill=active ? 0xff081991 : 0;
                break;
            case WAVE:
                size=active ? 38 : 26;
                ink=active ? Color.WHITE : 0xffdde6fc;
                holder.icon.setScaleX(active ? 1.28f : 0.9f);
                holder.icon.setScaleY(active ? 1.28f : 0.9f);
                holder.label.setShadowLayer(active ? px(9) : 0,0,0,0xff659fff);
                break;
            case BLUE:
                fill=0xff08112c;
                holder.label.setVisibility(active ? View.VISIBLE : View.GONE);
                holder.label.setBackgroundColor(0xff1045aa);
                holder.label.setText("Open");
                rim=active ? Color.WHITE : 0;
                break;
            case CINEMA:
                radius=16; fill=0xec111319; rim=active ? Color.WHITE : 0;
                break;
            case EIGHTIES:
                size=23; radius=9; fill=0xee100818; rim=active ? 0xffff47df : 0x80492c59;
                break;
            default: break;
        }
        holder.label.setTextSize(TypedValue.COMPLEX_UNIT_PX,px(size));
        holder.label.setTextColor(ink);
        holder.card.setBackground(DialLayout.shape(fill,0,0,px(radius)));
        holder.card.setForeground(DialLayout.shape(0,rim,px(active ? 4 : 1),px(radius)));
    }
}
