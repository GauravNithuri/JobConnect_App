package com.example.jobconnect;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.jobconnect.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().setDecorFitsSystemWindows(false);

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setTitle("JobConnect");
        binding.toolbar.setNavigationIconTint(Color.WHITE);

        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                binding.toolbar,
                R.string.app_name,
                R.string.app_name
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavController navController =
                Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if(id == R.id.menu_dashboard){
                navController.navigate(R.id.SecondFragment);
            }

            else if(id == R.id.menu_logout){

                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(MainActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            drawerLayout.closeDrawers();
            return true;
        });

        // header info
        View headerView = navigationView.getHeaderView(0);

        TextView tvEmail = headerView.findViewById(R.id.tvUserEmail);
        TextView tvName = headerView.findViewById(R.id.tvUserName);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if(user != null){
            tvEmail.setText(user.getEmail());
            tvName.setText("User");
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(toggle.onOptionsItemSelected(item)){
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}