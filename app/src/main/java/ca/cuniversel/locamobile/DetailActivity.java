package ca.cuniversel.locamobile;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

import ca.cuniversel.locamobile.reseau.ClientApi;
import ca.cuniversel.locamobile.reseau.Logement;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    private static final String TAG = "LocaMobile";

    // Seul extra transmis par la liste : l'id du logement
    public static final String CLE_ID = "id";

    private TextView etat, titre, ville, prix, voyageurs, proprietaire;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barres.left + 48, barres.top + 48, barres.right + 48, barres.bottom + 48);
            return insets;
        });

        etat = findViewById(R.id.etat);
        titre = findViewById(R.id.detailTitre);
        ville = findViewById(R.id.detailVille);
        prix = findViewById(R.id.detailPrix);
        voyageurs = findViewById(R.id.detailVoyageurs);
        proprietaire = findViewById(R.id.detailProprietaire);

        int id = getIntent().getIntExtra(CLE_ID, -1);
        // id = 999;   // ← Étape 6 : retirer les // pour tester le 404, puis les remettre

        etat.setText("Chargement…");

        ClientApi.get().trouverLogement(id).enqueue(new Callback<Logement>() {
            @Override
            public void onResponse(@NonNull Call<Logement> call,
                                   @NonNull Response<Logement> reponse) {
                Log.d(TAG, call.request().url() + " → code " + reponse.code());

                if (reponse.isSuccessful() && reponse.body() != null) {
                    afficher(reponse.body());
                } else if (reponse.code() == 404) {
                    etat.setText("Ce logement n'existe plus (404).");
                } else {
                    etat.setText("Erreur HTTP " + reponse.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Logement> call, @NonNull Throwable t) {
                Log.e(TAG, "Échec : " + t.getMessage());
                etat.setText("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private void afficher(Logement l) {
        etat.setVisibility(View.GONE);
        titre.setText(l.titre);
        ville.setText(l.ville);
        prix.setText(String.format(Locale.CANADA_FRENCH, "%.2f $ / nuit", l.prixParNuit));
        voyageurs.setText("Voyageurs : " + l.nbVoyageurs);
        proprietaire.setText("Propriétaire : " + l.proprietaireNom);
    }
}