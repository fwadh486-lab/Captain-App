package com.captain.football;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.util.Base64;
import com.android.billingclient.api.*;
import com.google.android.gms.ads.*;
import com.google.android.ump.*;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

final class Commerce {
 private static final String PRODUCT="captain_pro";
 private final Activity activity; private final FrameLayout slot; private final Runnable changed; private final SharedPreferences prefs;
 private BillingClient billing; private ConsentInformation consent; private AdView ad;
 private volatile boolean pro; private boolean initialized=false,connecting=false,closed=false,consentRequested=false;
 Commerce(Activity activity,FrameLayout slot,Runnable changed){this.activity=activity;this.slot=slot;this.changed=changed;prefs=activity.getSharedPreferences("captain_entitlement",Context.MODE_PRIVATE);pro=billingEnabled()&&prefs.getBoolean("verified_pro",false);}
 boolean isPro(){return pro;}
 boolean billingEnabled(){return !BuildConfig.DEBUG&&!BuildConfig.PLAY_PUBLIC_KEY.isEmpty();}
 boolean adsEnabled(){return !BuildConfig.DEBUG&&!BuildConfig.BANNER_ID.isEmpty();}
 private void ui(Runnable r){activity.runOnUiThread(()->{if(!closed)r.run();});}
 private void message(String text){Toast.makeText(activity,text,Toast.LENGTH_SHORT).show();}
 void start(){if(billingEnabled()){billing=BillingClient.newBuilder(activity).setListener((result,purchases)->ui(()->{if(result.getResponseCode()==BillingClient.BillingResponseCode.OK&&purchases!=null){for(Purchase p:purchases)accept(p);refresh();}else if(result.getResponseCode()==BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED)refresh();else if(result.getResponseCode()!=BillingClient.BillingResponseCode.USER_CANCELED)message("تعذر إتمام الشراء");})).enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()).enableAutoServiceReconnection().build();connect();}if(adsEnabled())requestConsent();}
 private void connect(){if(billing==null||billing.isReady()||connecting)return;connecting=true;billing.startConnection(new BillingClientStateListener(){public void onBillingSetupFinished(BillingResult r){ui(()->{connecting=false;if(r.getResponseCode()==BillingClient.BillingResponseCode.OK)refresh();});}public void onBillingServiceDisconnected(){ui(()->connecting=false);}});}
 void refresh(){if(billing==null)return;if(!billing.isReady()){connect();return;}billing.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),(r,ps)->ui(()->{if(r.getResponseCode()!=BillingClient.BillingResponseCode.OK)return;boolean owned=false;for(Purchase p:ps)if(p.getProducts().contains(PRODUCT)&&p.getPurchaseState()==Purchase.PurchaseState.PURCHASED&&verify(p)){owned=true;accept(p);}if(!owned)setPro(false);}));}
 private boolean verify(Purchase p){try{byte[] key=Base64.decode(BuildConfig.PLAY_PUBLIC_KEY,Base64.DEFAULT);Signature sig=Signature.getInstance("SHA1withRSA");sig.initVerify(KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(key)));sig.update(p.getOriginalJson().getBytes(StandardCharsets.UTF_8));return sig.verify(Base64.decode(p.getSignature(),Base64.DEFAULT));}catch(Exception e){return false;}}
 private void accept(Purchase p){if(!p.getProducts().contains(PRODUCT)||p.getPurchaseState()!=Purchase.PurchaseState.PURCHASED||!verify(p))return;if(p.isAcknowledged()){setPro(true);return;}billing.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build(),r->ui(()->{if(r.getResponseCode()==BillingClient.BillingResponseCode.OK)setPro(true);}));}
 private void setPro(boolean value){pro=value;prefs.edit().putBoolean("verified_pro",value).apply();if(value)hideAds();else maybeAds();changed.run();}
 void restore(){if(!billingEnabled()){message("الشراء غير متاح حالياً");return;}refresh();message("تم طلب استعادة المشتريات من Google Play");}
 void buy(){if(!billingEnabled()||billing==null||!billing.isReady()){connect();message("Google Play غير متاح حالياً");return;}if(pro){message("Captain Pro مفعل");return;}QueryProductDetailsParams.Product product=QueryProductDetailsParams.Product.newBuilder().setProductId(PRODUCT).setProductType(BillingClient.ProductType.INAPP).build();
 billing.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(Collections.singletonList(product)).build(),(result,details)->ui(()->{if(result.getResponseCode()!=BillingClient.BillingResponseCode.OK||details.getProductDetailsList().isEmpty()){message("المنتج لم يُفعّل بعد في Google Play");return;}ProductDetails d=details.getProductDetailsList().get(0);List<ProductDetails.OneTimePurchaseOfferDetails> offers=d.getOneTimePurchaseOfferDetailsList();if(offers==null||offers.isEmpty()){message("لا يوجد عرض شراء متاح");return;}BillingFlowParams.ProductDetailsParams params=BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).setOfferToken(offers.get(0).getOfferToken()).build();BillingResult launch=billing.launchBillingFlow(activity,BillingFlowParams.newBuilder().setProductDetailsParamsList(Collections.singletonList(params)).build());if(launch.getResponseCode()!=BillingClient.BillingResponseCode.OK)message("تعذر فتح صفحة الشراء");}));}
 private void requestConsent(){if(consentRequested)return;consentRequested=true;consent=UserMessagingPlatform.getConsentInformation(activity);consent.requestConsentInfoUpdate(activity,new ConsentRequestParameters.Builder().build(),()->UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity,error->maybeAds()),error->maybeAds());}
 void privacy(){if(consent==null)return;UserMessagingPlatform.showPrivacyOptionsForm(activity,error->{hideAds();maybeAds();if(error!=null)message("خيارات الخصوصية غير متاحة حالياً");});}
 private void hideAds(){if(ad!=null){slot.removeView(ad);ad.destroy();ad=null;}slot.setVisibility(View.GONE);}
 private void maybeAds(){if(closed||pro||!adsEnabled()||consent==null||!consent.canRequestAds()||ad!=null)return;if(!initialized){initialized=true;MobileAds.initialize(activity,status->ui(()->showBanner()));}else showBanner();}
 private void showBanner(){if(closed||pro||ad!=null||consent==null||!consent.canRequestAds())return;ad=new AdView(activity);ad.setAdUnitId(BuildConfig.BANNER_ID);ad.setAdSize(AdSize.BANNER);slot.addView(ad,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));ad.setAdListener(new AdListener(){@Override public void onAdLoaded(){if(!closed&&!pro)slot.setVisibility(View.VISIBLE);}@Override public void onAdFailedToLoad(LoadAdError e){slot.setVisibility(View.GONE);}});ad.loadAd(new AdRequest.Builder().build());}
 void close(){closed=true;hideAds();if(billing!=null)billing.endConnection();}
}
