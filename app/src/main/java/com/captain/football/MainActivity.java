package com.captain.football;
import android.app.Activity;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.webkit.*;
import android.view.*;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.view.Gravity;
import android.util.Base64;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
 private WebView web; private Commerce commerce; private LinearLayout root; private FrameLayout adSlot; private ValueCallback<Uri[]> fileCallback; private static final int PICK=100;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);web.setBackgroundColor(0xff101916);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff101916);adSlot=new FrameLayout(this);adSlot.setVisibility(View.GONE);root.addView(adSlot,new LinearLayout.LayoutParams(-1,-2));root.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
  root.setOnApplyWindowInsetsListener((v,insets)->{if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(i.left,i.top,i.right,i.bottom);}else{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());}return insets;});
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);s.setAllowContentAccess(true);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setBlockNetworkLoads(true);web.addJavascriptInterface(new Bridge(),"CaptainNative");
  web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !r.getUrl().toString().equals("file:///android_asset/index.html");}});
  web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams params){if(fileCallback!=null)fileCallback.onReceiveValue(null);fileCallback=cb;try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,PICK);return true;}catch(Exception e){fileCallback=null;cb.onReceiveValue(null);return false;}}});web.loadUrl("file:///android_asset/index.html");commerce=new Commerce(this,adSlot,()->web.evaluateJavascript("if(typeof page!==\u0027undefined\u0027&&page===\u0027settings\u0027)render()",null));commerce.start();}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==PICK&&fileCallback!=null){fileCallback.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);fileCallback=null;}}
 @Override protected void onResume(){super.onResume();if(commerce!=null)commerce.refresh();}
 @Override protected void onDestroy(){if(commerce!=null)commerce.close();if(web!=null)web.destroy();super.onDestroy();}
 private void message(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
 private Uri writeFile(Uri collection,String name,String mime,String folder,byte[] bytes)throws Exception{ContentValues v=new ContentValues();v.put(MediaStore.MediaColumns.DISPLAY_NAME,name);v.put(MediaStore.MediaColumns.MIME_TYPE,mime);v.put(MediaStore.MediaColumns.RELATIVE_PATH,folder);v.put(MediaStore.MediaColumns.IS_PENDING,1);Uri u=getContentResolver().insert(collection,v);if(u==null)throw new Exception("Cannot create file");try(OutputStream out=getContentResolver().openOutputStream(u)){if(out==null)throw new Exception("Cannot open file");out.write(bytes);}catch(Exception e){getContentResolver().delete(u,null,null);throw e;}v.clear();v.put(MediaStore.MediaColumns.IS_PENDING,0);getContentResolver().update(u,v,null,null);return u;}
 class Bridge {
 @JavascriptInterface public boolean isPro(){return commerce!=null&&commerce.isPro();}
 @JavascriptInterface public boolean commerceAvailable(){return commerce!=null&&commerce.billingEnabled();}
 @JavascriptInterface public boolean adsAvailable(){return commerce!=null&&commerce.adsEnabled();}
 @JavascriptInterface public void buyPro(){runOnUiThread(()->{if(commerce!=null)commerce.buy();});}
 @JavascriptInterface public void restorePro(){runOnUiThread(()->{if(commerce!=null)commerce.restore();});}
 @JavascriptInterface public void privacyOptions(){runOnUiThread(()->{if(commerce!=null)commerce.privacy();});}

 @JavascriptInterface public void copyText(String s){runOnUiThread(()->{ClipboardManager c=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);c.setPrimaryClip(ClipData.newPlainText("Captain",s));});}
 @JavascriptInterface public void savePoster(String data,String name,boolean share){runOnUiThread(()->{try{if(!data.startsWith("data:image/png;base64,")||!name.matches("captain-[0-9]+\\.png"))throw new Exception();byte[] bytes=Base64.decode(data.substring(data.indexOf(',')+1),Base64.DEFAULT);Uri u=writeFile(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,name,"image/png","Pictures/Captain",bytes);if(share){Intent send=new Intent(Intent.ACTION_SEND);send.setType("image/png");send.putExtra(Intent.EXTRA_STREAM,u);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"مشاركة البوستر"));}else message("تم حفظ الصورة في المعرض");}catch(Exception e){message("تعذر حفظ الصورة");}});}
 @JavascriptInterface public void saveBackup(String data){runOnUiThread(()->{try{writeFile(MediaStore.Downloads.EXTERNAL_CONTENT_URI,"captain-backup-"+System.currentTimeMillis()+".json","application/json","Download/Captain",data.getBytes(StandardCharsets.UTF_8));message("تم حفظ النسخة الاحتياطية في التنزيلات");}catch(Exception e){message("تعذر حفظ النسخة الاحتياطية");}});}
 }
}
