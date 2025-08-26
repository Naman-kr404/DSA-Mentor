package com.example.dsa_rag;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EditText input =findViewById(R.id.input);
        TextView response1=findViewById(R.id.response);
        Button btn=findViewById(R.id.btn);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ques = input.getText().toString();
                Toast.makeText(MainActivity.this, "ques", Toast.LENGTH_SHORT).show();
                RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
                String url = "https://dsa-queries-rag-4.onrender.com/query";

// Create request body
                JSONObject jsonBody = new JSONObject();
                try {
                    jsonBody.put("question", ques);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                        Request.Method.POST,
                        url,
                        jsonBody,
                        new Response.Listener<JSONObject>() {
                            @Override
                            public void onResponse(JSONObject response) {
                                try {
                                    String receivedText = response.getString("received");
                                    response1.setText(receivedText);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    response1.setText("Error parsing response");
                                }
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                response1.setText("Error: " + error.toString());
                            }
                        }
                ) {
                    @Override
                    public Map<String, String> getHeaders() throws AuthFailureError {
                        Map<String, String> headers = new HashMap<>();
//                        headers.put("x-goog-api-key", API_KEY);
                        headers.put("Content-Type", "application/json");
                        return headers;
                    }
                };
                jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                        30000, // 30 seconds timeout
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES, // default retries
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT // default backoff multiplier
                ));


// Add request to queue
                queue.add(jsonObjectRequest);

            }
        });
    }
}