package com.alinaj.topvpn;

import android.app.*;
import android.view.*;
import com.alinaj.topvpn.R;

import android.widget.*;

import com.alinaj.topvpn.activities.*;


public class ServerSelectDialog
{
    private ListView mListView;
    private View v;
    private OpenVPNClient context;
    private AlertDialog mDialog;


    public ServerSelectDialog(final OpenVPNClient context)
    {
        this.context = context;
        v = LayoutInflater.from(context).inflate(R.layout.server_dialog, null);
        mDialog = new AlertDialog.Builder(context).create();
        mDialog.setView(v);

        if (mDialog.getWindow() != null) {
            mDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }


        mListView = (ListView)findViewById(R.id.server_list_dialog);
        mListView.setAdapter(context.mServerAdapter);

        mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                context.onServerSelected(position);
                closeDialog();
            }
        });

        mListView.postDelayed(new Runnable() {

            @Override
            public void run()
            {
                mListView.smoothScrollToPosition(context.mServerAdapter.getServerPosition());
                context.mServerAdapter.notifyDataSetChanged();
                // TODO: Implement this method
            }


        }, 500);

    }
    public void show()
    {
        mDialog.show();
    }
    private View findViewById(int id)
    {
        // TODO: Implement this method
        return v.findViewById(id);
    }
    public void closeDialog()
    {
        mDialog.dismiss();
    }
}
