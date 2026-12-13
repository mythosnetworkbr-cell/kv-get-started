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
        fields=null;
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

    private double totalIncome(){double n=0;for(String k:incomeKeys)n+=value(k);return n;}
    private double totalExpense(){double n=0;for(String k:expenseKeys)n+=value(k);return n;}
    private String assistantAnswer(String raw){
        String q=raw.toLowerCase(Locale.ROOT);
        double income=totalIncome(), expense=totalExpense(), balance=income-expense;
        if(q.contains("saldo")||q.contains("sobrou")||q.contains("sobra")||q.contains("disponível"))
            return "Receitas: "+money(income)+". Despesas: "+money(expense)+". Saldo estimado: "+money(balance)+". "+(balance>=0?"Seu orçamento está positivo.":"Atenção: suas despesas superam as receitas.")+" Salve os valores editados antes de pedir uma nova análise.";
        if(q.contains("receita")||q.contains("ganho")||q.contains("salário")||q.contains("salario"))
            return "As receitas cadastradas somam "+money(income)+". Confira se férias, 13º e adicionais realmente serão recebidos no período.";
        if(q.contains("despesa")||q.contains("gasto")||q.contains("conta"))
            return "Despesas totais: "+money(expense)+". Casa: "+money(value("casa_jan")+value("casa_fev"))+"; gasolina: "+money(value("gasolina"))+"; cigarros: "+money(value("cigarros"))+"; passagens: "+money(value("ida")+value("volta"))+".";
        if(q.contains("econom")||q.contains("guardar")||q.contains("poupar")||q.contains("meta"))
            return balance>0?"Com saldo de "+money(balance)+", uma meta inicial seria guardar 10% ("+money(balance*0.10)+") e manter o restante para imprevistos.":"Não há saldo positivo estimado para poupar. Revise despesas não essenciais e confira as receitas.";
        if(q.contains("passagem")||q.contains("viagem")||q.contains("viajar"))
            return "Passagens cadastradas: ida "+money(value("ida"))+", volta "+money(value("volta"))+". Total: "+money(value("ida")+value("volta"))+". Saldo após as despesas atuais: "+money(balance)+".";
        if(q.contains("casa")||q.contains("aluguel")||q.contains("moradia"))
            return "Os valores de casa somam "+money(value("casa_jan")+value("casa_fev"))+" para janeiro e fevereiro. Confirme se todas as contas da moradia estão incluídas.";
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+(?:[.,]\\d{1,2})?)").matcher(q);
        if((q.contains("compr")||q.contains("posso")||q.contains("pagar"))&&m.find()){
            double cost=0;try{cost=Double.parseDouble(m.group(1).replace(",","."));}catch(Exception ignored){}
            double after=balance-cost;
            return "Uma compra de "+money(cost)+" deixaria saldo estimado de "+money(after)+". "+(after>0?"Cabe matematicamente no orçamento atual, mas reserve dinheiro para despesas ainda não cadastradas.":"A compra deixaria seu orçamento negativo ou sem margem. Recomendo adiar ou reduzir o valor.");
        }
        if(q.contains("ajuda")||q.contains("como funciona")||q.contains("o que você faz"))
            return "Sou sua assistente financeira local. Posso analisar saldo, receitas, despesas, passagens, gastos da casa, compras e metas de economia. Experimente: 'Como está meu saldo?' ou 'Posso comprar algo de 300 reais?'.";
        return "Posso analisar seus números. Pergunte sobre saldo, receitas, despesas, passagens, casa, economia ou se uma compra cabe no orçamento. Salve primeiro os valores editados na tela principal.";
    }
    private void showAssistant(){
        base();
        root.addView(text("ASSISTENTE FINANCEIRA",14,NEON_GREEN,true));
        root.addView(text("Sua IA de controle",27,Color.WHITE,true));
        root.addView(text("Funciona no aparelho, sem assinatura, chave de API ou envio dos seus dados financeiros à internet. As respostas são análises locais do orçamento.",13,0xFFB8C5D8,false));
        LinearLayout chat=new LinearLayout(this);chat.setOrientation(1);root.addView(chat);
        if(assistantHistory.isEmpty())assistantHistory.add("IA: Olá! Posso analisar seu saldo, despesas, passagens e metas. O que deseja saber?");
        for(String line:assistantHistory){
            boolean ai=line.startsWith("IA:");
            TextView bubble=text(line,14,ai?NEON_GREEN:Color.WHITE,false);
            bubble.setPadding(dp(12),dp(10),dp(12),dp(10));
            android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
            bg.setColor(ai?0xFF10251F:0xFF111C32);bg.setCornerRadius(dp(12));bg.setStroke(dp(1),ai?NEON_GREEN:NEON_BLUE);
            bubble.setBackground(bg);
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.bottomMargin=dp(8);chat.addView(bubble,bp);
        }
        EditText question=new EditText(this);question.setSingleLine(false);question.setMinLines(2);
        question.setHint("Digite sua pergunta financeira...");question.setTextColor(Color.WHITE);question.setHintTextColor(0xFF8794AA);
        question.setPadding(dp(12),dp(10),dp(12),dp(10));question.setBackgroundTintList(android.content.res.ColorStateList.valueOf(NEON_BLUE));
        root.addView(question,new LinearLayout.LayoutParams(-1,-2));
        button("Enviar pergunta",()->{String q=question.getText().toString().trim();if(q.isEmpty()){msg("Digite uma pergunta.");return;}assistantHistory.add("Você: "+q);assistantHistory.add("IA: "+assistantAnswer(q));showAssistant();});
        button("Analisar meu orçamento",()->{assistantHistory.add("Você: Faça uma análise completa.");double bal=totalIncome()-totalExpense();assistantHistory.add("IA: Receitas "+money(totalIncome())+". Despesas "+money(totalExpense())+". Saldo "+money(bal)+". "+(bal>=0?"Mantenha uma reserva e revise gastos variáveis.":"Revise despesas não essenciais e confira se todas as receitas foram cadastradas."));showAssistant();});
        button("Voltar ao controle",()->showDashboard());
        root.addView(text("Esta versão usa regras e cálculos locais; não é um modelo generativo online nem substitui orientação profissional.",11,0xFF8794AA,false));
    }
}
