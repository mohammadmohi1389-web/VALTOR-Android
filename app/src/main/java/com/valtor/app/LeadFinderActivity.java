package com.valtor.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeadFinderActivity extends Activity {
    private final int navy=Color.rgb(12,21,39), panel=Color.rgb(27,41,63), gold=Color.rgb(220,180,92), white=Color.WHITE, muted=Color.rgb(185,196,211);
    private final String[] categories={"پوشاک و مزون","طلا و بدلیجات","مبلمان و دکوراسیون","لوازم آرایشی","کالای دیجیتال","فروشگاه‌های عمومی"};
    private Spinner categorySpinner, limitSpinner;
    private EditText keywordInput;
    private CheckBox contactOnlyCheck, autoSaveCheck;
    private LinearLayout resultsBox;
    private TextView statusText;
    private Button searchButton;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ArrayList<JSONObject> found=new ArrayList<>();

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(navy); getWindow().setNavigationBarColor(navy);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20,18,20,16); root.setBackgroundColor(navy); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView brand=new TextView(this); brand.setText("VALTOR  /  DISCOVERY"); brand.setTextColor(gold); brand.setTextSize(23); brand.setTypeface(null,Typeface.BOLD); brand.setGravity(Gravity.CENTER); root.addView(brand);
        TextView intro=new TextView(this); intro.setText("موتور کشف هوشمند مشتریان ایتا"); intro.setTextColor(white); intro.setTextSize(16); intro.setGravity(Gravity.CENTER); intro.setPadding(0,5,0,16); root.addView(intro);
        LinearLayout form=card(); root.addView(form);
        addLabel(form,"حوزهٔ هدف");
        categorySpinner=new Spinner(this); ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,categories); adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); categorySpinner.setAdapter(adapter); form.addView(categorySpinner);
        addLabel(form,"کلیدواژهٔ تکمیلی (اختیاری)");
        keywordInput=new EditText(this); keywordInput.setSingleLine(true); keywordInput.setTextColor(white); keywordInput.setHintTextColor(muted); keywordInput.setHint("مثلاً فروش عمده، لباس زنانه، مزون"); keywordInput.setPadding(14,8,14,8); form.addView(keywordInput);
        addLabel(form,"تعداد نتایج در هر جست‌وجو");
        limitSpinner=new Spinner(this); ArrayAdapter<String> limits=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,new String[]{"۱۰ کانال","۲۰ کانال","۳۰ کانال"}); limits.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); limitSpinner.setAdapter(limits); limitSpinner.setSelection(1); form.addView(limitSpinner);
        contactOnlyCheck=new CheckBox(this); contactOnlyCheck.setText("فقط کانال‌های دارای راه ارتباطی عمومی"); contactOnlyCheck.setTextColor(white); contactOnlyCheck.setButtonTintList(android.content.res.ColorStateList.valueOf(gold)); form.addView(contactOnlyCheck);
        autoSaveCheck=new CheckBox(this); autoSaveCheck.setText("ذخیرهٔ خودکار نتایج در فهرست مشتریان"); autoSaveCheck.setTextColor(white); autoSaveCheck.setButtonTintList(android.content.res.ColorStateList.valueOf(gold)); form.addView(autoSaveCheck);
        searchButton=button("شروع کشف کانال‌ها"); form.addView(searchButton);
        statusText=new TextView(this); statusText.setText("آمادهٔ جست‌وجو در صفحات عمومی و نتایج وب"); statusText.setTextColor(muted); statusText.setTextSize(12); statusText.setPadding(4,12,4,8); form.addView(statusText);
        TextView resultTitle=new TextView(this); resultTitle.setText("کانال‌های کشف‌شده"); resultTitle.setTextColor(gold); resultTitle.setTextSize(18); resultTitle.setTypeface(null,Typeface.BOLD); resultTitle.setPadding(2,18,2,8); root.addView(resultTitle);
        ScrollView scroll=new ScrollView(this); resultsBox=new LinearLayout(this); resultsBox.setOrientation(LinearLayout.VERTICAL); scroll.addView(resultsBox); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        searchButton.setOnClickListener(v->startSearch());
        setContentView(root); showEmpty("هنوز جست‌وجویی انجام نشده است.");
    }

    private LinearLayout card(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(16,14,16,14); l.setBackground(bg(panel,22)); return l; }
    private GradientDrawable bg(int color,int radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); d.setStroke(1,Color.rgb(62,78,101)); return d; }
    private Button button(String text){ Button b=new Button(this); b.setText(text); b.setTextColor(navy); b.setTypeface(null,Typeface.BOLD); b.setBackground(bg(gold,18)); return b; }
    private void addLabel(LinearLayout box,String s){ TextView t=new TextView(this); t.setText(s); t.setTextColor(gold); t.setTextSize(13); t.setPadding(0,7,0,3); box.addView(t); }
    private void showEmpty(String s){ resultsBox.removeAllViews(); TextView t=new TextView(this); t.setText(s); t.setTextColor(muted); t.setGravity(Gravity.CENTER); t.setPadding(10,30,10,30); resultsBox.addView(t); }

    private void startSearch(){
        final String category=categorySpinner.getSelectedItem().toString();
        final String extra=keywordInput.getText().toString().trim();
        final String query=category+(extra.isEmpty()?"":" "+extra);
        final int maxResults=limitSpinner.getSelectedItemPosition()==0?10:(limitSpinner.getSelectedItemPosition()==2?30:20);
        final boolean onlyContact=contactOnlyCheck.isChecked();
        final boolean autoSave=autoSaveCheck.isChecked();
        searchButton.setEnabled(false); searchButton.setText("در حال جست‌وجو…"); statusText.setText("در حال یافتن لینک‌های عمومی و بررسی اطلاعات کانال‌ها");
        found.clear(); showEmpty("در حال جست‌وجو…");
        worker.execute(()->{
            ArrayList<String> links=new ArrayList<>(); String error=null;
            try { links=searchPublicWeb(query,maxResults); } catch(Exception e){ error=e.getMessage(); }
            final ArrayList<String> candidates=links; final String failure=error;
            handler.post(()->{
                if(failure!=null && candidates.isEmpty()){ finishSearch("جست‌وجو ناموفق بود: "+failure); return; }
                if(candidates.isEmpty()){ finishSearch("در این جست‌وجو لینک عمومی قابل‌استخراجی پیدا نشد. کلیدواژهٔ دیگری امتحان کن."); return; }
                statusText.setText(candidates.size()+" لینک عمومی پیدا شد؛ در حال بررسی اطلاعات کانال‌ها…");
            });
            for(String link:candidates){
                try{
                    JSONObject data=EitaaChannelAnalyzer.analyze(link);
                    if(!data.optBoolean("success")) continue;
                    JSONObject item=new JSONObject();
                    item.put("link",link); item.put("category",category);
                    item.put("channelName",data.optString("channelName",""));
                    item.put("description",data.optString("description",""));
                    item.put("publicContact",data.optString("publicContact",""));
                    item.put("publicManagerName",data.optString("publicManagerName",""));
                    item.put("image",data.optString("image",""));
                    item.put("source","جست‌وجوی وب عمومی");
                    item.put("status","در انتظار بررسی"); item.put("analysis","کشف خودکار");
                    if(onlyContact && item.optString("publicContact","").isEmpty() && item.optString("publicManagerName","").isEmpty()) continue;
                    synchronized(found){ found.add(item); }
                    if(autoSave) saveLeadSilently(item);
                    handler.post(()->addResultCard(item,autoSave));
                }catch(Exception ignored){}
            }
            handler.post(()->finishSearch("بررسی تمام شد؛ "+found.size()+" کانال قابل‌دسترسی ثبت شد."));
        });
    }

    private ArrayList<String> searchPublicWeb(String query,int maxResults) throws Exception {
        String q="site:eitaa.com "+query+" کانال";
        URL url=new URL("https://html.duckduckgo.com/html/?q="+URLEncoder.encode(q,"UTF-8"));
        HttpURLConnection c=(HttpURLConnection)url.openConnection();
        c.setConnectTimeout(12000); c.setReadTimeout(15000); c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36");
        Set<String> unique=new LinkedHashSet<>();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8))){
            String line; StringBuilder html=new StringBuilder(); int total=0;
            while((line=r.readLine())!=null && total<1200000){ html.append(line).append('\n'); total+=line.length(); }
            String body=URLDecoder.decode(html.toString().replace("&amp;","&").replace("&#x2F;","/"),"UTF-8");
            Matcher m=Pattern.compile("https?://(?:www\\.)?eitaa\\.com/[A-Za-z0-9_]{4,}",Pattern.CASE_INSENSITIVE).matcher(body);
            while(m.find() && unique.size()<maxResults){ String link=m.group().replaceAll("[).,;]+$",""); if(!link.matches("(?i).*eitaa\\.com/(?:login|share|faq|about|apps?)(?:/.*)?$")) unique.add(link); }
        } finally { c.disconnect(); }
        return new ArrayList<>(unique);
    }

    private void addResultCard(JSONObject item,boolean autoSaved){
        if(resultsBox.getChildCount()==1 && resultsBox.getChildAt(0) instanceof TextView && found.size()==1) resultsBox.removeAllViews();
        LinearLayout box=card(); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,6,0,8); resultsBox.addView(box,lp);
        String name=item.optString("channelName","").trim(); if(name.isEmpty()) name=item.optString("link");
        TextView title=new TextView(this); title.setText(name); title.setTextColor(gold); title.setTextSize(17); title.setTypeface(null,Typeface.BOLD); box.addView(title);
        TextView desc=new TextView(this); String description=item.optString("description",""); desc.setText(description.isEmpty()?"توضیحات عمومی در صفحه پیدا نشد":description); desc.setTextColor(white); desc.setTextSize(13); desc.setPadding(0,5,0,5); box.addView(desc);
        String manager=item.optString("publicManagerName",""); String contact=item.optString("publicContact","");
        TextView contactView=new TextView(this); contactView.setText("نام مدیرِ درج‌شده: "+(manager.isEmpty()?"در صفحه عمومی مشخص نیست":manager)+"\nراه ارتباطی عمومی: "+(contact.isEmpty()?"در صفحه عمومی پیدا نشد":contact)); contactView.setTextColor(muted); contactView.setTextSize(12); box.addView(contactView);
        TextView link=new TextView(this); link.setText(item.optString("link")); link.setTextColor(gold); link.setTextSize(12); link.setPadding(0,6,0,6); box.addView(link);
        LinearLayout actions=new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button save=button(autoSaved?"ذخیره شد":"ذخیره مشتری"); if(autoSaved) save.setEnabled(false); Button open=button("مشاهده کانال");
        actions.addView(save,new LinearLayout.LayoutParams(0,-2,1)); actions.addView(open,new LinearLayout.LayoutParams(0,-2,1)); box.addView(actions);
        save.setOnClickListener(v->saveLead(item,save)); open.setOnClickListener(v->{ try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(item.optString("link"))));}catch(Exception e){Toast.makeText(this,"امکان بازکردن لینک نیست",Toast.LENGTH_SHORT).show();}});
    }

    private void saveLead(JSONObject item,Button b){
        if(saveLeadSilently(item)){ b.setText("ذخیره شد"); b.setEnabled(false); Toast.makeText(this,"مشتری به فهرست VALTOR اضافه شد",Toast.LENGTH_SHORT).show(); }
        else Toast.makeText(this,"این کانال قبلاً ذخیره شده یا ذخیره ناموفق بود",Toast.LENGTH_SHORT).show();
    }

    private boolean saveLeadSilently(JSONObject item){
        try{
            android.content.SharedPreferences prefs=getSharedPreferences("VALTOR_DATA",MODE_PRIVATE);
            JSONArray list=new JSONArray(prefs.getString("channels","[]"));
            String url=item.optString("link");
            for(int i=0;i<list.length();i++){ JSONObject old=list.optJSONObject(i); if(old!=null && url.equalsIgnoreCase(old.optString("link"))) return false; }
            JSONObject lead=new JSONObject(item.toString()); lead.put("score",0); lead.put("priority","امتیازدهی نشده"); lead.put("productScore",0); lead.put("imageScore",0); lead.put("activityScore",0); lead.put("potentialScore",0); lead.put("contactScore",0);
            list.put(lead); prefs.edit().putString("channels",list.toString()).apply(); return true;
        }catch(Exception e){return false;}
    }

    private void finishSearch(String message){ searchButton.setEnabled(true); searchButton.setText("جست‌وجوی دوباره"); statusText.setText(message); if(found.isEmpty() && resultsBox.getChildCount()==0) showEmpty(message); }
    @Override protected void onDestroy(){ super.onDestroy(); worker.shutdownNow(); }
}
