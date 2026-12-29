package lab.s2jh.core.util;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.swing.ImageIcon;

import org.apache.commons.lang3.StringUtils;

public class WatermarkUtils {
	
	 /**   
     * 给图片添加水印、可设置水印图片旋转角度   
     * @param iconPath 水印图片路径   
     * @param srcImgPath 源图片路径   
     * @param targerPath 目标图片路径   
     * @param degree 水印图片旋转角度 
     */    
    public static Boolean markImageByIcon(String iconPath, String srcfile, String targerPath, Integer degree, Integer pos, Integer d) {
        	OutputStream os = null;
        	
        try {
        	File file=new File(srcfile);
        	if(file.exists()){
        		// ImageIO 支持的图片类型 : [BMP, bmp, jpg, JPG, wbmp, jpeg, png, PNG, JPEG, WBMP, GIF, gif]
                String types = Arrays.toString(ImageIO.getReaderFormatNames());
              
                String suffix = null;
                // 获取图片后缀
                if(file.getName().indexOf(".") > -1) {
                    suffix = file.getName().substring(file.getName().lastIndexOf(".") + 1);
                    //System.err.println(suffix);
                }// 类型和图片后缀全部小写，然后判断后缀是否合法
                if(suffix == null || types.toLowerCase().indexOf(suffix.toLowerCase()) < 0){
                    return false;
                }
                String format= StringUtils.substringAfterLast(srcfile, ".");
                Iterator iterator=ImageIO.getImageReadersByFormatName(format);
                ImageReader reader = (ImageReader) iterator.next();
                InputStream in = new FileInputStream(srcfile);
                ImageInputStream iis = ImageIO.createImageInputStream(in);
                reader.setInput(iis, true);
                ImageReadParam param = reader.getDefaultReadParam();
        		BufferedImage buffImg = reader.read(0, param);
                //BufferedImage buffImg = new BufferedImage(srcImg.getWidth(null),     
                //srcImg.getHeight(null), BufferedImage.TYPE_INT_RGB);
                // 得到画笔对象     
                // Graphics g= buffImg.getGraphics();     
                Graphics2D g = buffImg.createGraphics();     
        
                // 设置对线段的锯齿状边缘处理     
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); 
       
                g.drawImage(buffImg.getScaledInstance(buffImg.getWidth(null), buffImg.getHeight(null), Image.SCALE_SMOOTH), 0, 0, null);     
      
                if (null != degree) {     
                    // 设置水印旋转     
                    g.rotate(Math.toRadians(degree),(double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);     
                }     
                // 水印图象的路径 水印一般为gif或者png的，这样可设置透明度    
                ImageIcon imgIcon = new ImageIcon(iconPath);
                // 得到Image对象。     
                Image img = imgIcon.getImage();
                float alpha = (float) ((d*10)/100.0); // 透明度
                //System.err.println("透明度:"+alpha);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, alpha));
                
                // 表示水印图片的位置
                //原图长和宽
                int srch=buffImg.getHeight();
                int srcw=buffImg.getWidth();
               //水印图长和宽
                int srcIconh=imgIcon.getIconHeight();
                int srcIconw=imgIcon.getIconWidth();
                
                //System.err.println("H:"+srch+" W:"+srcw+" h:"+srcIconw+" w:"+srcIconh);
                if((srch < (srcIconh*2+20)) && (srcw < (srcIconw*2+20))){
                	return false;
                }
                int px = 128;//平铺间隔
                switch (pos) {
					case 1://左上角
						g.drawImage(img, 10, 10, null);
						break;
					case 2://左下角
						g.drawImage(img, 10, (srch - srcIconh - 10), null);
						break;
					case 3://右上角
						g.drawImage(img, (srcw - srcIconw - 10), 10, null);
						break;
					case 4://右下角
						g.drawImage(img, (srcw - srcIconw - 10), (srch - srcIconh - 10), null);
						break;
					case 5://中间
						g.drawImage(img, (srcw - srcIconw)/2, (srch - srcIconh)/2, null);
						break;
					case 6://4个角加中间
						//左上角
	                    g.drawImage(img, 10, 10, null);
	                    //左下角
	                    g.drawImage(img, 10, (srch - srcIconh - 10), null);
	                    //右上角
	                    g.drawImage(img, (srcw - srcIconw - 10), 10, null);
	                    //右下角
	                    g.drawImage(img, (srcw - srcIconw - 10), (srch - srcIconh - 10), null);
	                    //中间
	                    g.drawImage(img, (srcw - srcIconw)/2, (srch - srcIconh)/2, null);
						break;
					case 7://平铺-128px
						px = 128;
					case 8://平铺-256px
						if(pos==8){px = 256;}
						for(int i=0; i<srcw/(srcIconw+px); i++){
	                		for(int j=0; j<srch/(srcIconh+px); j++){
	                			g.drawImage(img, (px*(i+1)+srcIconw*i), (px*(j+1)+srcIconh*j), null);
	                			//System.err.println("i:"+i+" W:"+(px*(i+1)+srcIconw*i)+" j:"+j+" w:"+(px*(j+1)+srcIconh*j));
	                		}
	                	}
						break;
						
					default://左上角
						g.drawImage(img, 10, 10, null);
						break;
				}
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER));     
                g.dispose();
                os = new FileOutputStream(targerPath);
                // 生成图片     
                ImageIO.write(buffImg, suffix, os);
                os.flush(); 
                os.close();
        	}else{
        		return false;
        	}
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (null != os)
                    os.close();
            } catch (Exception e) {
                e.printStackTrace();
            }     
        }
        return true;
    }
    
    public static void main(String[] args) {
        // 原图位置, 输出图片位置, 水印文字颜色, 水印文字  
    	//System.err.println(markImageByIcon("E:\\logo-1.png", "E:\\test.jpg", "E:\\test1.jpg",null, 4,3));
    	//System.err.println(markImageByIcon("E:\\logo-1.png", "E:\\test.jpg", "E:\\test2.jpg",null, 4,4));
    	//System.err.println(markImageByIcon("E:\\logo-1.png", "E:\\test.jpg", "E:\\test3.jpg",null, 4,5));
    	System.err.println(markImageByIcon("E:\\logo-1.png", "E:\\test.jpg", "E:\\test-7.jpg",null, 7,3));
    	System.err.println(markImageByIcon("E:\\logo-1.png", "E:\\test.jpg", "E:\\test-8.jpg",null, 8,3));
   }  

}
