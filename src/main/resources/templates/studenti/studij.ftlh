<#-- Polja o studiju; koriste ih profil i prijava na konkurs. -->
<label>Univerzitet <input name="nazivUniverziteta" value="${unos.nazivUniverziteta!}" maxlength="255"></label>
<label>Fakultet <input name="nazivFakulteta" value="${unos.nazivFakulteta!}" maxlength="255"></label>
<label>Smjer <input name="smjer" value="${unos.smjer!}" maxlength="255"></label>
<label>Ciklus studija
  <select name="ciklusStudija"><option value="">Odaberite</option><@o.opcije lista=ciklusi izabrano=unos.ciklusStudija!/></select>
</label>
<label>Godina studija <input type="number" name="godinaStudija" value="${unos.godinaStudija!}" min="1" max="8"></label>
<label>Prosjek ocjena <input name="prosjekOcjena" value="${unos.prosjekOcjena!}" inputmode="decimal" placeholder="8.50"></label>
