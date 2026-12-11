package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoDao {

    private final DbHelper helper;

    public CampeonatoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Campeonato> listar() {
        String sql = "SELECT * FROM " + CampeonatoT.TABLA + " ORDER BY " + CampeonatoT.ANIO + " DESC, " + CampeonatoT.DENOMINACION;
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Campeonato obtener(long id) {
        String sql = "SELECT * FROM " + CampeonatoT.TABLA + " WHERE " + CampeonatoT.ID + " = ?";
        List<Campeonato> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    public long insertar(Campeonato c) {
        ContentValues v = aValores(c);
        return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, v);
    }

    public void actualizar(Campeonato c) {
        helper.getWritableDatabase().update(CampeonatoT.TABLA, aValores(c),
                CampeonatoT.ID + " = ?", new String[]{String.valueOf(c.id)});
    }

    public void eliminar(long id) {
        helper.getWritableDatabase().delete(CampeonatoT.TABLA,
                CampeonatoT.ID + " = ?", new String[]{String.valueOf(id)});
    }

    public boolean inscribirEquipo(long idCampeonato, long idEquipo, long usuarioId) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, usuarioId);
        long r = helper.getWritableDatabase().insertWithOnConflict(
                InscripcionEquipoT.TABLA, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        return r != -1;
    }

    public boolean desinscribirEquipo(long idCampeonato, long idEquipo) {
        int filas = helper.getWritableDatabase().delete(InscripcionEquipoT.TABLA,
                InscripcionEquipoT.ID_CAMPEONATO + " = ? AND " + InscripcionEquipoT.ID_EQUIPO + " = ?",
                new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)});
        return filas > 0;
    }

    public List<Equipo> listarEquiposDeCampeonato(long idCampeonato) {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM " + EquipoT.TABLA + " e " +
                "JOIN " + InscripcionEquipoT.TABLA + " ie ON ie." + InscripcionEquipoT.ID_EQUIPO + " = e." + EquipoT.ID + " " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE ie." + InscripcionEquipoT.ID_CAMPEONATO + " = ? " +
                "ORDER BY e.nombre";
        return leerListaEquipos(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)}));
    }

    public List<Equipo> listarEquiposNoInscritos(long idCampeonato) {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM " + EquipoT.TABLA + " e " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE e." + EquipoT.ID + " NOT IN (" +
                "  SELECT " + InscripcionEquipoT.ID_EQUIPO + " FROM " + InscripcionEquipoT.TABLA + " WHERE " + InscripcionEquipoT.ID_CAMPEONATO + " = ?" +
                ") " +
                "ORDER BY e.nombre";
        return leerListaEquipos(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)}));
    }

    private ContentValues aValores(Campeonato c) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, c.denominacion);
        v.put(CampeonatoT.TEMPORADA, c.temporada);
        v.put(CampeonatoT.ANIO, c.anio);
        v.put(CampeonatoT.FECHA_INICIO, c.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, c.fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, c.puntosVictoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, c.puntosEmpate);
        v.put(CampeonatoT.ESTADO, c.estado);
        return v;
    }

    private List<Campeonato> leerLista(Cursor c) {
        List<Campeonato> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iIni = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEst = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

            while (c.moveToNext()) {
                Campeonato item = new Campeonato();
                item.id = c.getLong(iId);
                item.denominacion = c.getString(iDenom);
                item.temporada = c.getString(iTemp);
                item.anio = c.getInt(iAnio);
                item.fechaInicio = c.getString(iIni);
                item.fechaFin = c.getString(iFin);
                item.puntosVictoria = c.getInt(iVic);
                item.puntosEmpate = c.getInt(iEmp);
                item.estado = c.getString(iEst);
                lista.add(item);
            }
        } finally {
            c.close();
        }
        return lista;
    }

    private List<Equipo> leerListaEquipos(Cursor c) {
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
