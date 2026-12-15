package br.com.mythos.controlefinanceiro;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.*;
import android.widget.*;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private final String PREF="financeiro_local";
    private LinearLayout root;
    private EditText emailField, passField;
    private boolean registering=false;
    private final String[] incomeNames={"Salário de janeiro","Férias","2ª parcela do 13º","Adicional de feriado","Outras receitas"};
    private final String[] incomeKeys={"salario","ferias","decimo","feriado","outras_receitas"};
    private final String[] expenseNames={"Casa - janeiro","Casa - fevereiro","Gasolina","Cigarros","Passagem de ida","Passagem de volta","Outras despesas"};
    private final String[] expenseKeys={"casa_jan","casa_fev","gasolina","cigarros","ida","volta","outras_despesas"};
    private EditText[] fields;
    private TextView summaryView;
    private final ArrayList<String> assistantHistory=new ArrayList<>();
    private static final int BG=0xFF070B14, PANEL=0xFF101827, PANEL2=0xFF0C1422;
    private static final int NEON_RED=0xFFFF4568, NEON_BLUE=0xFF32AEFF, NEON_GREEN=0xFF42E6A4;
    private static final int MUTED=0xFFAAB6C9;

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(0);showAuth();}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);return d;
    }
    private void base(){root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);root.setPadding(dp(18),dp(10),dp(18),dp(12));root.setFocusableInTouchMode(true);setContentView(root);}
    private TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setIncludeFontPadding(true);t.setPadding(0,dp(4),0,dp(4));
        if(color==NEON_RED||color==NEON_BLUE||color==NEON_GREEN)t.setShadowLayer(dp(10),0,0,color);
        return t;
    }
    private LinearLayout card(LinearLayout parent,int color,int stroke,int top){
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(16),dp(14),dp(16),dp(14));
        box.setBackground(shape(color,stroke,18));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);parent.addView(box,p);return box;
    }
    private EditText edit(String hint,String value,boolean password){
        EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setHint(hint);
        e.setTextColor(Color.WHITE);e.setHintTextColor(0xFF718097);e.setTextSize(16);
        e.setPadding(dp(14),dp(11),dp(14),dp(11));e.setBackground(shape(PANEL2,0xFF29415D,12));
        e.setInputType(password?129:33);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.bottomMargin=dp(10);root.addView(e,p);return e;
    }
    private Button button(String label,Runnable action){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setTextColor(Color.WHITE);b.setPadding(dp(12),0,dp(12),0);b.setBackground(shape(0xFF167FC4,NEON_BLUE,14));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.topMargin=dp(10);root.addView(b,p);
        b.setOnClickListener(v->action.run());return b;
    }
    private void showAuth(){
        base();
        root.addView(text("FYN",42,Color.WHITE,true));\n        root.addView(text("FINANÇAS INTELIGENTES",11,NEON_GREEN,true));
        root.addView(text("Seu dinheiro.\nSuas escolhas.",31,Color.WHITE,true));
        root.addView(text(registering?"Crie seu acesso neste aparelho.":"Entre para acompanhar suas receitas, despesas e metas.",14,MUTED,false));
        LinearLayout box=card(root,PANEL,0xFF1E3853,22);
        box.addView(text("ACESSO LOCAL",12,NEON_GREEN,true));
        emailField=edit("Seu e-mail","",false);passField=edit("Senha (mínimo 6 caracteres)","",true);
        button(registering?"Criar minha conta":"Entrar no aplicativo",()->authenticate());
        button(registering?"Voltar para login":"Criar conta",()->{registering=!registering;showAuth();});
        root.addView(text("Seus dados financeiros ficam armazenados neste aparelho. Não há sincronização na nuvem.",12,MUTED,false));
    }
    private String hash(String value)throws Exception{
        MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] bytes=md.digest(value.getBytes("UTF-8"));
        StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format(Locale.US,"%02x",b));return out.toString();
    }
    private void authenticate(){
        String email=emailField.getText().toString().trim().toLowerCase(Locale.ROOT),pass=passField.getText().toString();
        if(!email.contains("@")||pass.length()<6){msg("Informe um e-mail válido e uma senha com pelo menos 6 caracteres.");return;}
        try{
            SharedPreferences p=getSharedPreferences(PREF,0);String saved=p.getString("email","");
            if(registering){if(!saved.isEmpty()){msg("Já existe uma conta neste aparelho.");return;}
                p.edit().putString("email",email).putString("password_hash",hash(pass)).apply();showDashboard();
            }else if(email.equals(saved)&&hash(pass).equals(p.getString("password_hash","")))showDashboard();
            else msg("E-mail ou senha incorretos.");
        }catch(Exception e){msg("Não foi possível validar a conta.");}
    }
    private void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String money(double v){return String.format(new Locale("pt","BR"),"R$ %,.2f",v);}
    private String display(double v){return String.format(new Locale("pt","BR"),"%,.2f",v);}
    private double parseMoney(String raw){
        if(raw==null)return 0;
        String s=raw.replace("R$","").replace(" ","").trim();
        if(s.isEmpty())return 0;
        if(s.contains(",")){s=s.replace(".","").replace(",",".");}
        try{return Math.max(0,Double.parseDouble(s));}catch(Exception e){return 0;}
    }
    private double defaultValue(String key){
        switch(key){
            case "salario":return 2488;case "ferias":return 2845.27;case "decimo":return 592.50;case "feriado":return 84.72;
            case "casa_jan":case "casa_fev":return 1300;case "gasolina":case "cigarros":return 600;
            case "ida":case "volta":return 201.99;default:return 0;
        }
    }
    private double value(String key){return getSharedPreferences(PREF,0).getFloat(key,(float)defaultValue(key));}
    private void showDashboard(){
        fields=null;summaryView=null;base();root.addView(text("FYN  /  PAINEL",11,NEON_BLUE,true));
        root.addView(text("Seu dinheiro.",28,Color.WHITE,true));root.addView(text("Visão geral • tudo em um só lugar",12,MUTED,false));
        double in=totalIncome(),out=totalExpense(),balance=in-out;LinearLayout summary=card(root,0xFF102238,NEON_BLUE,12);
        summary.addView(text("SALDO DISPONÍVEL",11,NEON_BLUE,true));summary.addView(text(money(balance),30,balance>=0?NEON_GREEN:NEON_RED,true));
        summary.addView(text("Saldo calculado com seus lançamentos salvos",11,MUTED,false));
        LinearLayout pair=new LinearLayout(this);pair.setOrientation(0);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(82));pp.topMargin=dp(8);root.addView(pair,pp);
        LinearLayout ic=card(pair,0xFF10251F,0xFF27634E,0);ic.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1));ic.addView(text("RECEITAS",10,NEON_GREEN,true));ic.addView(text(money(in),15,Color.WHITE,true));
        LinearLayout ec=card(pair,0xFF2A1420,0xFF713047,0);ec.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1));ec.addView(text("DESPESAS",10,NEON_RED,true));ec.addView(text(money(out),15,Color.WHITE,true));
        LinearLayout spacer=new LinearLayout(this);root.addView(spacer,new LinearLayout.LayoutParams(1,0,1));
        button("＋  EDITAR RECEITAS",()->showEditor(true));button("－  EDITAR DESPESAS",()->showEditor(false));
        button("✦  ASSISTENTE FINANCEIRA",()->showAssistant());root.addView(text("Dados salvos somente neste aparelho.",10,MUTED,false));
        button("SAIR DA CONTA",()->{registering=false;showAuth();});
    }
    private void showEditor(boolean income){
        fields=new EditText[incomeKeys.length+expenseKeys.length];summaryView=null;base();
        root.addView(text("FYN  /  LANÇAMENTOS",11,NEON_BLUE,true));root.addView(text(income?"Receitas":"Despesas",26,Color.WHITE,true));
        root.addView(text(income?"Entradas previstas":"Contas e gastos previstos",12,MUTED,false));
        String[] names=income?incomeNames:expenseNames;String[] keys=income?incomeKeys:expenseKeys;int offset=income?0:incomeKeys.length;
        for(int i=0;i<keys.length;i++){LinearLayout row=new LinearLayout(this);row.setOrientation(0);row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(51));rp.topMargin=dp(2);root.addView(row,rp);
            TextView label=text(names[i],12,0xFFD9E2F0,true);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(8194);e.setText(display(value(keys[i])));e.setTextColor(Color.WHITE);e.setTextSize(15);e.setGravity(Gravity.CENTER);e.setPadding(dp(5),0,dp(5),0);e.setBackground(shape(PANEL2,income?0xFF27634E:0xFF713047,10));
            row.addView(e,new LinearLayout.LayoutParams(dp(122),dp(40)));fields[offset+i]=e;}
        LinearLayout spacer=new LinearLayout(this);root.addView(spacer,new LinearLayout.LayoutParams(1,0,1));
        button("SALVAR ALTERAÇÕES",()->saveValues());button(income?"IR PARA DESPESAS":"IR PARA RECEITAS",()->showEditor(!income));button("VOLTAR AO PAINEL",()->showDashboard());
    }
    private void addMoneyField(LinearLayout parent,String label,String key,int index){
        TextView title=text(label,13,0xFFD9E2F0,true);title.setPadding(0,dp(10),0,dp(4));parent.addView(title);
        float stored=getSharedPreferences(PREF,0).getFloat(key,(float)defaultValue(key));
        EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(8194);e.setText(display(stored));
        e.setTextColor(Color.WHITE);e.setTextSize(17);e.setPadding(dp(13),dp(8),dp(13),dp(8));
        e.setBackground(shape(PANEL2,0xFF285078,11));
        parent.addView(e,new LinearLayout.LayoutParams(-1,dp(48)));fields[index]=e;
        e.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){updateSummary();}
            public void afterTextChanged(Editable e){}
        });
    }
    private double readFields(boolean income){
        double sum=0;int start=income?0:incomeKeys.length,end=income?incomeKeys.length:incomeKeys.length+expenseKeys.length;String[] keys=income?incomeKeys:expenseKeys;
        for(int i=start;i<end;i++){EditText e=fields==null?null:fields[i];sum+=e==null?value(keys[i-start]):parseMoney(e.getText().toString());}return sum;
    }
    private void updateSummary(){
        if(summaryView==null||fields==null)return;
        double in=readFields(true),out=readFields(false),balance=in-out;
        summaryView.setText(money(balance));summaryView.setTextColor(balance>=0?NEON_GREEN:NEON_RED);
        TextView detail=(TextView)summaryView.getTag();
        if(detail!=null)detail.setText("Receitas: "+money(in)+"\nDespesas: "+money(out));
    }
    private void saveValues(){
        if(fields==null)return;SharedPreferences.Editor ed=getSharedPreferences(PREF,0).edit();
        for(int i=0;i<fields.length;i++)if(fields[i]!=null){String key=i<incomeKeys.length?incomeKeys[i]:expenseKeys[i-incomeKeys.length];ed.putFloat(key,(float)parseMoney(fields[i].getText().toString()));}
        ed.putBoolean("has_saved",true);ed.apply();try{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}catch(Exception ignored){}
        msg("Alterações salvas.");showDashboard();
    }
    private double totalIncome(){return readFieldsIfVisible(true);}
    private double totalExpense(){return readFieldsIfVisible(false);}
    private double readFieldsIfVisible(boolean income){
        if(fields!=null){boolean complete=true;for(EditText e:fields)if(e==null){complete=false;break;}if(complete)return readFields(income);}
        double n=0;String[] keys=income?incomeKeys:expenseKeys;for(String k:keys)n+=value(k);return n;
    }
    private String assistantAnswer(String raw){
        String q=raw.toLowerCase(Locale.ROOT);double income=totalIncome(),expense=totalExpense(),balance=income-expense;
        if(q.contains("saldo")||q.contains("sobrou")||q.contains("sobra")||q.contains("disponível"))
            return "Receitas: "+money(income)+". Despesas: "+money(expense)+". Saldo estimado: "+money(balance)+". "+(balance>=0?"Seu orçamento está positivo.":"Atenção: suas despesas superam as receitas.")+" Salve os valores editados para mantê-los no aparelho.";
        if(q.contains("receita")||q.contains("ganho")||q.contains("salário")||q.contains("salario"))
            return "As receitas cadastradas somam "+money(income)+". Confira se férias, 13º e adicionais realmente serão recebidos no período.";
        if(q.contains("despesa")||q.contains("gasto")||q.contains("conta"))
            return "Despesas totais: "+money(expense)+". Moradia: "+money(value("casa_jan")+value("casa_fev"))+"; gasolina: "+money(value("gasolina"))+"; cigarros: "+money(value("cigarros"))+"; passagens: "+money(value("ida")+value("volta"))+".";
        if(q.contains("econom")||q.contains("guardar")||q.contains("poupar")||q.contains("meta"))
            return balance>0?"Com saldo de "+money(balance)+", uma meta inicial seria guardar 10% ("+money(balance*0.10)+") e manter o restante para imprevistos.":"Não há saldo positivo estimado para poupar. Revise despesas não essenciais e confira as receitas.";
        if(q.contains("passagem")||q.contains("viagem")||q.contains("viajar"))
            return "Passagens cadastradas: ida "+money(value("ida"))+", volta "+money(value("volta"))+". Total: "+money(value("ida")+value("volta"))+". Saldo estimado após as despesas: "+money(balance)+".";
        if(q.contains("casa")||q.contains("aluguel")||q.contains("moradia"))
            return "Os valores de moradia somam "+money(value("casa_jan")+value("casa_fev"))+" para janeiro e fevereiro. Confirme se todas as contas estão incluídas.";
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+(?:[.,]\\d{1,2})?)").matcher(q);
        if((q.contains("compr")||q.contains("posso")||q.contains("pagar"))&&m.find()){
            double cost=parseMoney(m.group(1));double after=balance-cost;
            return "Uma compra de "+money(cost)+" deixaria saldo estimado de "+money(after)+". "+(after>0?"Cabe matematicamente no orçamento, mas mantenha uma reserva.":"A compra deixaria seu orçamento negativo ou sem margem. Considere adiar ou reduzir o valor.");
        }
        if(q.contains("ajuda")||q.contains("como funciona")||q.contains("o que você faz"))
            return "Sou sua assistente financeira local. Posso analisar saldo, receitas, despesas, passagens, moradia, compras e metas. Experimente: 'Como está meu saldo?' ou 'Posso comprar algo de 300 reais?'.";
        return "Posso analisar seus números. Pergunte sobre saldo, receitas, despesas, passagens, moradia, economia ou compras. Salve os valores antes de sair da tela.";
    }
    private void showAssistant(){
        fields=null;summaryView=null;base();root.addView(text("FYN  /  ASSISTENTE",11,NEON_GREEN,true));
        root.addView(text("Assistente IA",26,Color.WHITE,true));root.addView(text("Pergunte sobre seu orçamento.",12,MUTED,false));
        if(assistantHistory.isEmpty())assistantHistory.add("IA: Olá! Posso analisar saldo, despesas, passagens e metas.");
        LinearLayout chat=card(root,PANEL,0xFF244B45,10);
        for(int i=Math.max(0,assistantHistory.size()-3);i<assistantHistory.size();i++){String line=assistantHistory.get(i);boolean ai=line.startsWith("IA:");
            TextView bubble=text(line,12,ai?NEON_GREEN:Color.WHITE,false);bubble.setPadding(dp(9),dp(7),dp(9),dp(7));bubble.setBackground(shape(ai?0xFF10251F:0xFF111C32,ai?0xFF27634E:0xFF294B70,10));
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.bottomMargin=dp(5);chat.addView(bubble,bp);}
        EditText question=new EditText(this);question.setSingleLine(true);question.setHint("Digite sua pergunta...");question.setTextColor(Color.WHITE);question.setHintTextColor(MUTED);question.setTextSize(14);question.setPadding(dp(12),dp(8),dp(12),dp(8));question.setBackground(shape(PANEL2,0xFF285078,12));root.addView(question,new LinearLayout.LayoutParams(-1,dp(48)));
        LinearLayout spacer=new LinearLayout(this);root.addView(spacer,new LinearLayout.LayoutParams(1,0,1));
        button("ENVIAR PERGUNTA",()->{String q=question.getText().toString().trim();if(q.isEmpty()){msg("Digite uma pergunta.");return;}assistantHistory.add("Você: "+q);assistantHistory.add("IA: "+assistantAnswer(q));showAssistant();});
        button("ANALISAR ORÇAMENTO",()->{double bal=totalIncome()-totalExpense();assistantHistory.add("IA: Receitas "+money(totalIncome())+" • Despesas "+money(totalExpense())+" • Saldo "+money(bal)+". "+(bal>=0?"Mantenha uma reserva.":"Revise despesas e confirme receitas."));showAssistant();});
        button("VOLTAR AO PAINEL",()->showDashboard());root.addView(text("Assistente local; seus dados não saem do aparelho.",10,MUTED,false));
    }

}
