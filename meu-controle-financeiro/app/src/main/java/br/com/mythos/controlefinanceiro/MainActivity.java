package br.com.mythos.controlefinanceiro;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private final String PREF="financeiro_local";
    private LinearLayout root, form;
    private EditText emailField, passField;
    private boolean registering=false;
    private final String[] incomeNames={"Salário de janeiro (R$)","Férias (R$)","2ª parcela do 13º (R$)","Adicional de feriado (R$)","Outras receitas (R$)"};
    private final String[] incomeKeys={"salario","ferias","decimo","feriado","outras_receitas"};
    private final String[] expenseNames={"Casa - janeiro (R$)","Casa - fevereiro (R$)","Gasolina (R$)","Cigarros (R$)","Passagem de ida (R$)","Passagem de volta (R$)","Outras despesas (R$)"};
    private final String[] expenseKeys={"casa_jan","casa_fev","gasolina","cigarros","ida","volta","outras_despesas"};
    private EditText[] fields;
    private final ArrayList<String> assistantHistory=new ArrayList<>();
    private static final int NEON_RED=0xFFFF3158, NEON_BLUE=0xFF28A8FF, NEON_GREEN=0xFF39F59A;

    @Override public void onCreate(Bundle b){super.onCreate(b); showAuth();}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private void base(){
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(22),dp(24),dp(22),dp(24));
        root.setBackgroundColor(Color.rgb(5,9,20));
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.addView(root); setContentView(scroll);
    }
    private TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setPadding(0,dp(7),0,dp(7)); if(color==NEON_RED||color==NEON_BLUE||color==NEON_GREEN)t.setShadowLayer(dp(9),0,0,color); return t;
    }
    private EditText edit(String hint,String value,boolean password){
        EditText e=new EditText(this); e.setSingleLine(true); e.setText(value); e.setHint(hint);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.LTGRAY); e.setPadding(dp(12),dp(10),dp(12),dp(10));
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(NEON_BLUE));
        if(password)e.setInputType(129); else e.setInputType(33);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52)); p.bottomMargin=dp(8); root.addView(e,p); return e;
    }
    private Button button(String label,Runnable action){
        Button b=new Button(this); b.setText(label); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(NEON_BLUE));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52)); p.topMargin=dp(8); root.addView(b,p);
        b.setOnClickListener(v->action.run()); return b;
    }
    private void showAuth(){
        base(); root.addView(text("MEU CONTROLE",15,0xFF9D8CFF,true));
        root.addView(text("Financeiro",32,Color.WHITE,true));
        root.addView(text(registering?"Crie sua conta local":"Entre para acessar seu controle",15,0xFFB8BED1,false));
        emailField=edit("Seu e-mail","",false); passField=edit("Senha","",true);
        button(registering?"Criar conta":"Entrar",()->authenticate());
        button(registering?"Voltar para login":"Criar conta",()->{registering=!registering;showAuth();});
        root.addView(text("Seus dados ficam salvos neste aparelho. Este primeiro acesso é local e não sincroniza com a nuvem.",12,0xFF9AA3B8,false));
    }
    private String hash(String value)throws Exception{
        MessageDigest md=MessageDigest.getInstance("SHA-256"); byte[] bytes=md.digest(value.getBytes("UTF-8"));
        StringBuilder out=new StringBuilder(); for(byte b:bytes)out.append(String.format(Locale.US,"%02x",b)); return out.toString();
    }
    private void authenticate(){
        String email=emailField.getText().toString().trim().toLowerCase(Locale.ROOT);
        String pass=passField.getText().toString();
        if(!email.contains("@")||pass.length()<6){msg("Informe um e-mail válido e uma senha com pelo menos 6 caracteres.");return;}
        try{
            SharedPreferences p=getSharedPreferences(PREF,0); String saved=p.getString("email","");
            if(registering){
                if(!saved.isEmpty()){msg("Já existe uma conta neste aparelho.");return;}
                p.edit().putString("email",email).putString("password_hash",hash(pass)).apply();
                showDashboard();
            }else{
                if(email.equals(saved)&&hash(pass).equals(p.getString("password_hash","")))showDashboard();
                else msg("E-mail ou senha incorretos.");
            }
        }catch(Exception e){msg("Não foi possível validar a conta.");}
    }
    private void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String money(double v){return String.format(new Locale("pt","BR"),"R$ %,.2f",v);}
    private double defaultValue(String key){
        switch(key){
            case "salario": return 2488;
            case "ferias": return 2845.27;
            case "decimo": return 592.50;
            case "feriado": return 84.72;
            case "casa_jan": case "casa_fev": return 1300;
            case "gasolina": case "cigarros": return 600;
            case "ida": case "volta": return 201.99;
            default: return 0;
        }
    }
    private double value(String key){return getSharedPreferences(PREF,0).getFloat(key,(float)defaultValue(key));}
    private void showDashboard(){
        base();
        root.addView(text("MEU CONTROLE FINANCEIRO",13,NEON_BLUE,true));
        root.addView(text("Seu resumo financeiro",27,Color.WHITE,true));
        root.addView(text("Valores iniciais são estimativas editáveis. Confira tudo antes de considerar o saldo final.",13,0xFFFFD479,false));
        form=new LinearLayout(this); form.setOrientation(1); root.addView(form);
        addSection("RECEITAS",NEON_GREEN);
        for(int i=0;i<incomeKeys.length;i++)addMoneyField(incomeNames[i],incomeKeys[i],new double[]{2488,2845.27,592.50,84.72,0}[i]);
        addSection("DESPESAS",NEON_RED);
        for(int i=0;i<expenseKeys.length;i++)addMoneyField(expenseNames[i],expenseKeys[i],new double[]{1300,1300,600,600,201.99,201.99,0}[i]);
        TextView summary=text("Saldo disponível: —",23,0xFF8CF0B2,true); root.addView(summary);
        button("Salvar valores e calcular",()->{
            SharedPreferences.Editor ed=getSharedPreferences(PREF,0).edit();
            for(int i=0;i<fields.length;i++){try{String s=fields[i].getText().toString().replace("R$","").replace(".","").replace(",",".").trim();ed.putFloat(i<incomeKeys.length?incomeKeys[i]:expenseKeys[i-incomeKeys.length],(float)Double.parseDouble(s));}catch(Exception ex){ed.putFloat(i<incomeKeys.length?incomeKeys[i]:expenseKeys[i-incomeKeys.length],0f);}}
            ed.putBoolean("has_saved",true); ed.apply(); updateSummary(summary);
            msg("Valores salvos neste aparelho.");
        });
        updateSummary(summary);
        button("Abrir IA Financeira",()->showAssistant());\n        button("Sair da conta",()->showAuth());
    }
    private void addSection(String title,int color){TextView t=text(title,15,color,true); t.setPadding(0,dp(18),0,dp(6));root.addView(t);}
    private void addMoneyField(String label,String key,double initial){
        root.addView(text(label,13,0xFFD9DEEA,false));
        float stored=getSharedPreferences(PREF,0).getFloat(key,(float)initial);
        EditText e=new EditText(this); e.setSingleLine(true); e.setInputType(8194);
        e.setText(String.format(Locale.US,"%.2f",stored));e.setTextColor(Color.WHITE);e.setPadding(dp(12),dp(6),dp(12),dp(6));
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(NEON_BLUE));
        root.addView(e,new LinearLayout.LayoutParams(-1,dp(46))); 
        if(fields==null){fields=new EditText[incomeKeys.length+expenseKeys.length];}
        int index=0;while(index<fields.length&&fields[index]!=null)index++;fields[index]=e;
    }
    private void updateSummary(TextView view){
        double in=0,out=0;for(String k:incomeKeys)in+=value(k);for(String k:expenseKeys)out+=value(k);
        // Before the first save, use the visible initial estimates.
        if(getSharedPreferences(PREF,0).getBoolean("has_saved",false)){}
        view.setText("Receitas: "+money(in)+"\nDespesas: "+money(out)+"\nSaldo disponível: "+money(in-out));
        view.setTextColor(in-out>=0?0xFF8CF0B2:0xFFFF8B8B);
    }
}
