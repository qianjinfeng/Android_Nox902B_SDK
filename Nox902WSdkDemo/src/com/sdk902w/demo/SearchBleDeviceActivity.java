package com.sdk902w.demo;

import android.Manifest;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.sdk902w.demo.R;
import com.sdk902w.demo.util.ActivityUtil;
import com.sdk902w.demo.util.BleDeviceNameUtil;
import com.sdk902w.demo.util.LogUtil;
import com.sleepace.sdk.core.nox.Nox2BManager;
import com.sleepace.sdk.core.nox.domain.BleNoxDeviceInfo;
import com.sleepace.sdk.domain.BleDevice;
import com.sleepace.sdk.interfs.IBleScanCallback;
import com.sleepace.sdk.interfs.IConnectionStateCallback;
import com.sleepace.sdk.interfs.IDeviceManager;
import com.sleepace.sdk.interfs.IResultCallback;
import com.sleepace.sdk.manager.CONNECTION_STATE;
import com.sleepace.sdk.manager.CallbackData;
import com.sleepace.sdk.manager.DeviceType;
import com.sleepace.sdk.manager.ble.BleHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class SearchBleDeviceActivity extends BaseActivity {
    private TextView tvRefresh;
    private ImageView ivRefresh;
    private View vRefresh;
    private ListView listView;
    private LayoutInflater inflater;
    private BleAdapter adapter;

    private boolean mScanning;

    private RotateAnimation animation;
    private ProgressDialog progressDialog;
    private BleDevice device;
    private View vLine;
    private BleHelper bleHelper;
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable mTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
                Toast.makeText(mActivity, "Connection Timeout", Toast.LENGTH_SHORT).show();
                mHelper.removeConnectionStateCallback(manualConnectionCallback);
                mHelper.disconnect();
            }
        }
    };

    private IConnectionStateCallback manualConnectionCallback = new IConnectionStateCallback() {
        @Override
        public void onStateChanged(IDeviceManager manager, final CONNECTION_STATE state) {
            LogUtil.log(TAG + " manualConnectionCallback state:" + state);
            if (state == CONNECTION_STATE.CONNECTED) {
                mHandler.removeCallbacks(mTimeoutRunnable);
                mHandler.postDelayed(mTimeoutRunnable, 10000); // 10 seconds for device info
                
                mHelper.getDeviceInfo(5000, new IResultCallback<BleNoxDeviceInfo>() {
                    @Override
                    public void onResultCallback(final CallbackData<BleNoxDeviceInfo> cd) {
                        if (!ActivityUtil.isActivityAlive(mActivity)) return;
                        LogUtil.log(TAG + " getDeviceInfo result:" + cd);
                        runOnUiThread(new Runnable() {
                            public void run() {
                                mHandler.removeCallbacks(mTimeoutRunnable);
                                if (cd.isSuccess()) {
                                    BleNoxDeviceInfo deviceInfo = cd.getResult();
                                    MainActivity.deviceName = device.getDeviceName();
                                    MainActivity.deviceId = deviceInfo.getDeviceID();
                                    MainActivity.version = deviceInfo.getFirmwareVersion();
                                    progressDialog.dismiss();
                                    mHelper.removeConnectionStateCallback(manualConnectionCallback);
                                    finish();
                                } else {
                                    progressDialog.dismiss();
                                    Toast.makeText(mActivity, "Fetch Device Info Failed", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                });
            } else if (state == CONNECTION_STATE.DISCONNECT) {
                runOnUiThread(new Runnable() {
                    public void run() {
                        mHandler.removeCallbacks(mTimeoutRunnable);
                        progressDialog.dismiss();
                        Toast.makeText(mActivity, "Device Disconnected", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bleHelper = BleHelper.getInstance(this);
        setContentView(R.layout.activity_search_ble);
        findView();
        initListener();
        initUI();
    }


    public void findView() {
        super.findView();
        vRefresh = findViewById(R.id.layout_refresh);
        tvRefresh = (TextView) findViewById(R.id.tv_refresh);
        ivRefresh = (ImageView) findViewById(R.id.iv_refresh);
        listView = (ListView) findViewById(R.id.list);
        vLine = findViewById(R.id.bottom_line);
    }

    public void initListener() {
        super.initListener();
        vRefresh.setOnClickListener(this);
        listView.setOnItemClickListener(onItemClickListener);
    }

    public void initUI() {
        inflater = getLayoutInflater();

        animation = new RotateAnimation(0f, 360f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        animation.setDuration(2000);//设置动画持续时间
        animation.setRepeatCount(Animation.INFINITE);
        animation.setInterpolator(new LinearInterpolator());

        tvTitle.setText(R.string.search_ble);
        adapter = new BleAdapter();
        listView.setAdapter(adapter);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getString(R.string.connect_device));
        progressDialog.setCancelable(false);
        progressDialog.setCanceledOnTouchOutside(false);

        vRefresh.postDelayed(new Runnable() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                vRefresh.performClick();
            }
        }, 500);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bleHelper != null) {
            bleHelper.stopScan();
        }
        mHelper.removeConnectionStateCallback(manualConnectionCallback);
        mHandler.removeCallbacks(mTimeoutRunnable);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == BleHelper.REQCODE_OPEN_BT) {

        }
    }

    private OnItemClickListener onItemClickListener = new OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            stopScan();
            device = adapter.getItem(position);
            progressDialog.show();
            
            mHelper.addConnectionStateCallback(manualConnectionCallback);
            mHandler.removeCallbacks(mTimeoutRunnable);
            mHandler.postDelayed(mTimeoutRunnable, 15000); // 15 seconds timeout
            
            // Bypass login sequence and connect directly via manager
            Nox2BManager.getInstance(mActivity).connectDevice(device.getAddress(), DeviceType.DEVICE_TYPE_NOX_2B, 10000);
        }
    };


    private void initRefreshView() {
//        tvRefresh.setText(R.string.refresh);
        ivRefresh.clearAnimation();
        ivRefresh.setImageResource(R.drawable.bg_refresh);
    }

    private void initSearchView() {
//        tvRefresh.setText(R.string.refreshing);
        ivRefresh.setImageResource(R.drawable.device_loading);
        ivRefresh.startAnimation(animation);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        if (v == vRefresh) {

            if (mScanning) {
                return;
            }

            if (checkBluetoothPermission()) {
                if (bleHelper.isBluetoothOpen()) {
                    scanBleDevice();
                } else {
                    Intent enabler = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                    startActivityForResult(enabler, BleHelper.REQCODE_OPEN_BT);
                }
            } else {
                requestBluetoothPermissions();
            }
        }
    }


    private boolean scanBleDevice() {

        if (!checkBluetoothPermission()) {
            LogUtil.log(TAG + " scanBleDevice skipped because permission check failed");
            requestBluetoothPermissions();
            return false;
        }

        if (!mScanning) {
            LogUtil.log(TAG + " scanBleDevice start");
            bleHelper.scanBleDevice(scanCallback);
            return true;
        }
        LogUtil.log(TAG + " scanBleDevice ignored because scan already running");
        return false;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // LogUtil.log(TAG+" onRequestPermissionsResult permissions:" + Arrays.toString(permissions)+",grantResults:"+ Arrays.toString(grantResults));
        LogUtil.log(TAG + " onRequestPermissionsResult requestCode=" + requestCode + ", permissions=" + Arrays.toString(permissions) + ", grantResults=" + Arrays.toString(grantResults));
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            boolean granted = true;
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }
            if (granted) {
                LogUtil.log(TAG + " onRequestPermissionsResult all permissions granted, retry scan");
                scanBleDevice();
            } else {
                LogUtil.log(TAG + " onRequestPermissionsResult some permissions denied");
                // User denied permissions; show rationale if needed.
                for (String permission : permissions) {
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                        //Toast.makeText(this, R.string.tips_permission, Toast.LENGTH_SHORT).show();
                        break;
                    }
                }
            }
        }
    }

    public void stopScan() {
        if (mScanning) {
            mScanning = false;
            initRefreshView();
            if (bleHelper != null) {
                bleHelper.stopScan();
            }
        }
    }


    private final IBleScanCallback scanCallback = new IBleScanCallback() {
        @Override
        public void onStartScan() {
            mScanning = true;
            initSearchView();
            adapter.clearData();
        }

        @Override
        public void onLeScan(final BluetoothDevice device, final int rssi, final byte[] scanRecord) {// Z1-140900000
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    String modelName = device.getName();
                    if (modelName != null) {
                        modelName = modelName.trim();
                    }

                    String deviceName = BleDeviceNameUtil.getBleDeviceName(0xff, scanRecord);
                    if (deviceName != null) {
                        deviceName = deviceName.trim();
                    }

//                  LogUtil.log(TAG+" onLeScan deviceName:" + deviceName);
                    boolean shouldAddDevice = false;
                    if (!TextUtils.isEmpty(deviceName) && (deviceName.startsWith("SN21") || deviceName.startsWith("SN22")) && deviceName.length() == 13) {
                        shouldAddDevice = true;
                    } else if (!TextUtils.isEmpty(modelName) && (modelName.toUpperCase().startsWith("SN21") || modelName.toUpperCase().startsWith("SN22"))) {
                        shouldAddDevice = true;
                    } else if (!TextUtils.isEmpty(device.getAddress())) {
                        shouldAddDevice = true;
                    }

                    if (shouldAddDevice) {
                        BleDevice ble = new BleDevice();
                        ble.setModelName(modelName);
                        ble.setAddress(device.getAddress());
                        ble.setDeviceName(deviceName);
                        ble.setDeviceId(deviceName != null ? deviceName : device.getAddress());
                        adapter.addBleDevice(ble);
                    }
                }
            });
        }

        @Override
        public void onStopScan() {
            mScanning = false;
            initRefreshView();
        }
    };


    class BleAdapter extends BaseAdapter {
        private List<BleDevice> list = new ArrayList<BleDevice>();


        class ViewHolder {
            TextView tvName;
            TextView tvDeviceId;
        }

        @Override
        public int getCount() {

            return list.size();
        }

        @Override
        public BleDevice getItem(int position) {

            return list.get(position);
        }

        @Override
        public long getItemId(int position) {

            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            ViewHolder holder = null;
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.list_reston_item, null);
                holder = new ViewHolder();
                holder.tvName = (TextView) convertView.findViewById(R.id.tv_name);
                holder.tvDeviceId = (TextView) convertView.findViewById(R.id.tv_deviceid);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            BleDevice item = getItem(position);
            holder.tvName.setText(item.getModelName());
            holder.tvDeviceId.setText(item.getDeviceName());
            return convertView;
        }

        public void addBleDevice(BleDevice bleDevice) {
            boolean exists = false;
            for (BleDevice d : list) {
                if (d.getAddress().equals(bleDevice.getAddress())) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                list.add(bleDevice);
                notifyDataSetChanged();
            }
        }

        public List<BleDevice> getData() {
            return list;
        }

        public void clearData() {
            list.clear();
            notifyDataSetChanged();
        }

        @Override
        public void notifyDataSetChanged() {
            // TODO Auto-generated method stub
            super.notifyDataSetChanged();
            if (getCount() > 0) {
                vLine.setVisibility(View.VISIBLE);
            } else {
                vLine.setVisibility(View.GONE);
            }
        }
    }

}
