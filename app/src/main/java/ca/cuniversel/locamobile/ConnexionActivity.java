package ca.cuniversel.locamobile;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import ca.cuniversel.locamobile.reseau.ClientApi;
import ca.cuniversel.locamobile.reseau.ConnexionRequete;
import ca.cuniversel.locamobile.reseau.Profil;
import ca.cuniversel.locamobile.reseau.TokenReponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConnexionActivity extends AppCompatActivity {

    private static final String TAG = "LocaMobile";

    private EditText champCourriel, champMotDePasse;
    private TextView resultat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_connexion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barres.left + 48, barres.top + 48, barres.right + 48, barres.bottom + 48);
            return insets;
        });

        champCourriel = findViewById(R.id.champCourriel);
        champMotDePasse = findViewById(R.id.champMotDePasse);
        resultat = findViewById(R.id.resultat);

        findViewById(R.id.boutonConnecter).setOnClickListener(v -> connecter());
    }

    // Étape 5 — Temps 1 : envoyer courriel + mot de passe
    private void connecter() {
        String courriel = champCourriel.getText().toString().trim();
        String motDePasse = champMotDePasse.getText().toString();

        if (courriel.isEmpty()) {
            champCourriel.setError("Courriel requis");
            return;
        }
        if (motDePasse.isEmpty()) {
            champMotDePasse.setError("Mot de passe requis");
            return;
        }

        resultat.setText("Connexion…");

        ClientApi.get().connecter(new ConnexionRequete(courriel, motDePasse))
                .enqueue(new Callback<TokenReponse>() {
                    @Override
                    public void onResponse(@NonNull Call<TokenReponse> call,
                                           @NonNull Response<TokenReponse> reponse) {
                        Log.d(TAG, "connexion → code " + reponse.code());

                        if (reponse.isSuccessful() && reponse.body() != null) {
                            TokenReponse t = reponse.body();
                            // On range le jeton et le nom (jamais le mot de passe)
                            Session.enregistrer(ConnexionActivity.this, t.token, t.nom);
                            // Le jeton existe enfin → c'est ICI qu'on appelle api/moi
                            chargerProfil(t.token);
                        } else {
                            // Étape 7 : le message du serveur est dans errorBody()
                            resultat.setText("Erreur " + reponse.code() + " : " + lireMessage(reponse));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TokenReponse> call, @NonNull Throwable t) {
                        Log.e(TAG, "Échec : " + t.getMessage());
                        resultat.setText("Serveur injoignable : " + t.getMessage());
                    }
                });
    }

    // Étape 6 — Temps 2 : présenter le jeton à l'endpoint protégé api/moi
    private void chargerProfil(String jeton) {
        String entete = "Bearer " + jeton;
        // String entete = "Bearer" + jeton;   // ← Étape 9 : expérience SANS l'espace

        ClientApi.get().monProfil(entete).enqueue(new Callback<Profil>() {
            @Override
            public void onResponse(@NonNull Call<Profil> call, @NonNull Response<Profil> reponse) {
                Log.d(TAG, "api/moi → code " + reponse.code());

                if (reponse.isSuccessful() && reponse.body() != null) {
                    Profil p = reponse.body();
                    resultat.setText("Connecté !"
                            + "\nNom : " + p.nom
                            + "\nRôle : " + p.role
                            + "\nCourriel : " + p.courriel
                            + "\nCode HTTP (api/moi) : " + reponse.code());
                } else {
                    resultat.setText("api/moi → Erreur " + reponse.code() + " : " + lireMessage(reponse));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Profil> call, @NonNull Throwable t) {
                Log.e(TAG, "Échec : " + t.getMessage());
                resultat.setText("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    // Lit le champ « message » du JSON d'erreur, sans écrire de classe
    private String lireMessage(Response<?> reponse) {
        try {
            if (reponse.errorBody() == null) return "(aucun message)";
            String texte = reponse.errorBody().string();
            if (texte.isEmpty()) return "(aucun message)";
            JsonObject json = new Gson().fromJson(texte, JsonObject.class);
            if (json != null && json.has("message")) {
                return json.get("message").getAsString();
            }
            return texte;
        } catch (Exception e) {
            return "(message illisible)";
        }
    }
}