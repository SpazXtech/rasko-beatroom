package studio.rasko.beatroom;
import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.*;
import java.io.*;
public class Main extends Activity {
    private WebView web;
    private File temp;
    private FileOutputStream stream;
    private boolean busy;
    public void onCreate(Bundle state){
        super.onCreate(state);
        web=new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(true);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setAllowFileAccessFromFileURLs(true);
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req){return true;}
            public boolean shouldOverrideUrlLoading(WebView view,String url){return true;}
        });
        web.addJavascriptInterface(new Export(),"Studio");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    public class Export {
        @JavascriptInterface public synchronized boolean begin(){
            if(busy)return false;
            try{temp=File.createTempFile("render",".wav",getCacheDir());stream=new FileOutputStream(temp);busy=true;return true;}
            catch(IOException e){return false;}
        }
        @JavascriptInterface public synchronized boolean chunk(String data){
            if(stream==null)return false;
            try{stream.write(Base64.decode(data,Base64.DEFAULT));return true;}
            catch(Exception e){cleanup();return false;}
        }
        @JavascriptInterface public synchronized void finish(String name){
            try{stream.close();stream=null;}catch(Exception e){cleanup();return;}
            runOnUiThread(()->startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/wav").putExtra(Intent.EXTRA_TITLE,name),17));
        }
    }
    private synchronized void cleanup(){if(stream!=null)try{stream.close();}catch(IOException ignored){}stream=null;if(temp!=null)temp.delete();temp=null;busy=false;}
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=17)return;
        if(result!=RESULT_OK||data==null){cleanup();web.evaluateJavascript("say('Export canceled.')",null);return;}
        new Thread(()->{boolean ok=false;
            try(InputStream in=new FileInputStream(temp);OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1)out.write(b,0,n);out.flush();ok=true;
            }catch(Exception ignored){}finally{cleanup();}
            String message=ok?"WAV saved.":"Export failed. Check available storage.";
            runOnUiThread(()->web.evaluateJavascript("say('"+message+"')",null));
        }).start();
    }
}