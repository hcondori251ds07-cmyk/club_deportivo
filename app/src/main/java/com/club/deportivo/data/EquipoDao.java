package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class EquipoDao {

    private final DbHelper helper;

    public EquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Equipo> listar() {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM " + EquipoT.TABLA + " e " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "ORDER BY e.nombre";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Equipo obtener(long id) {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM " + EquipoT.TABLA + " e " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE e." + EquipoT.ID + " = ?";
        List<Equipo> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    public long insertar(Equipo e) {
        ContentValues v = aValores(e);
        return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, v);
    }

    public void actualizar(Equipo e) {
        helper.getWritableDatabase().update(EquipoT.TABLA, aValores(e),
                EquipoT.ID + " = ?", new String[]{String.valueOf(e.id)});
    }

    public void eliminar(long id) {
        helper.getWritableDatabase().delete(EquipoT.TABLA,
                EquipoT.ID + " = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues aValores(Equipo e) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, e.dniDelegado);
        v.put(EquipoT.NOMBRE, e.nombre);
        v.put(EquipoT.LOGOTIPO_URL, e.logotipoUrl);
        v.put(EquipoT.ESTADO, e.estado);
        return v;
    }

    private List<Equipo> leerLista(Cursor c) {
        List<Equipo> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNom = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEst = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iDelNom = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo e = new Equipo();
                e.id = c.getLong(iId);
                e.dniDelegado = c.getString(iDni);
                e.nombre = c.getString(iNom);
                e.logotipoUrl = c.getString(iLogo);
                e.estado = c.getString(iEst);
                e.nombreDelegado = c.isNull(iDelNom) ? "" : c.getString(iDelNom);
                lista.add(e);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
