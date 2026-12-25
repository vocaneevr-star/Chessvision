package com.chessvision;

import android.graphics.Bitmap;
import android.graphics.Color;

/**
 * Lightweight screenshot board locator for chessboard screenshots.
 * Detects a centered square 8x8 board by alternating-cell contrast and
 * marks occupied squares. Piece identity is not yet inferred from silhouette.
 */
public final class BoardVision {
    public static class Result {
        public String message, fen;
        public int occupied;
        Result(String m,String f,int n){message=m;fen=f;occupied=n;}
    }
    private BoardVision(){}
    public static Result scan(Bitmap src) {
        if(src==null || src.getWidth()<300 || src.getHeight()<300)
            return new Result("Изображение слишком маленькое.", "—", 0);
        int w=src.getWidth(),h=src.getHeight();
        // Search square candidate regions in the middle/lower portion where online chessboards commonly sit.
        int max=Math.min(w,(int)(h*.78)), min=(int)(max*.42);
        int bestX=0,bestY=0,bestS=0; double best=-1;
        for(int side=min;side<=max;side+=Math.max(4,max/90)){
            for(int y=(int)(h*.12);y+side<h;y+=Math.max(3,side/24)){
                for(int x=0;x+side<=w;x+=Math.max(3,side/24)){
                    double score=checker(src,x,y,side);
                    if(score>best){best=score;bestX=x;bestY=y;bestS=side;}
                }
            }
        }
        if(bestS==0 || best<5.0) return new Result("Шахматная доска не найдена. Попробуй скриншот, где доска целиком видна.", "—",0);
        StringBuilder fen=new StringBuilder(); int total=0;
        for(int row=0;row<8;row++){
            int empty=0;
            for(int col=0;col<8;col++){
                int x=bestX+(int)((col+.5)*bestS/8), y=bestY+(int)((row+.5)*bestS/8);
                int dark=0,light=0;
                for(int dy=-5;dy<=5;dy+=5)for(int dx=-5;dx<=5;dx+=5){
                    int c=src.getPixel(Math.max(0,Math.min(w-1,x+dx)),Math.max(0,Math.min(h-1,y+dy)));
                    if(Color.red(c)+Color.green(c)+Color.blue(c)<390)dark++;else light++;
                }
                // Compare central pixel against its square background estimate; a piece tends to create local luminance/color variance.
                double variance=localVariance(src,x,y,Math.max(2,bestS/45));
                boolean occupied=variance>1500;
                if(occupied){if(empty>0){fen.append(empty);empty=0;} fen.append('?');total++;}
                else empty++;
            }
            if(empty>0)fen.append(empty);
            if(row<7)fen.append('/');
        }
        return new Result("Доска найдена приблизительно. '?' означает занятую клетку; распознавание конкретных фигур/цвета пока не завершено.",fen.toString(),total);
    }
    private static double checker(Bitmap b,int x,int y,int s){
        double[] a=new double[64]; double m=0;
        for(int r=0;r<8;r++)for(int c=0;c<8;c++){
            int px=x+(int)((c+.5)*s/8),py=y+(int)((r+.5)*s/8),k=r*8+c;
            int color=b.getPixel(px,py);a[k]=(Color.red(color)+Color.green(color)+Color.blue(color))/3.0;m+=a[k];
        }
        m/=64;double d0=0,d1=0,n0=0,n1=0;
        for(int r=0;r<8;r++)for(int c=0;c<8;c++){double v=a[r*8+c];if((r+c)%2==0){d0+=v;n0++;}else{d1+=v;n1++;}}
        return Math.abs(d0/n0-d1/n1);
    }
    private static double localVariance(Bitmap b,int x,int y,int radius){
        int center=b.getPixel(x,y);double lum=(Color.red(center)+Color.green(center)+Color.blue(center))/3.0, sum=0;int n=0;
        for(int dy=-radius;dy<=radius;dy++)for(int dx=-radius;dx<=radius;dx++){
            int px=Math.max(0,Math.min(b.getWidth()-1,x+dx)),py=Math.max(0,Math.min(b.getHeight()-1,y+dy));
            int c=b.getPixel(px,py);double v=(Color.red(c)+Color.green(c)+Color.blue(c))/3.0;sum+=(v-lum)*(v-lum);n++;
        } return sum/n;
    }
}
