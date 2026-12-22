<#-- Forma za novu kategoriju (POST) i izmjenu (PUT). -->
<#import "../dijelovi/okvir.ftlh" as o>
<#assign naslov = id???then("Uredi kategoriju", "Nova kategorija")>
<@o.stranica naslov=naslov>
<h1>${naslov}</h1>
<@o.greskaForme/>
<form class="kartica forma" method="post" action="<#if id??>/kategorije/${id}?_method=PUT<#else>/konkursi/${konkursId}/kategorije</#if>">
  <label class="siroko">Naziv kategorije <input name="naziv" value="${unos.naziv!}" maxlength="150" required></label>
  <label>Kvota stipendija <input type="number" name="kvotaStipendija" value="${unos.kvotaStipendija!}" min="1" required></label>
  <label>Minimalni prosjek (neobavezno) <input name="minProsjek" value="${unos.minProsjek!}" inputmode="decimal" placeholder="8.00"></label>
  <label class="siroko">Opis (neobavezno) <textarea name="opis" rows="3" maxlength="2000">${unos.opis!}</textarea></label>
  <label class="kvacica siroko"><input type="checkbox" name="aktivna" value="da"<#if (unos.aktivna!) == "da"> checked</#if>> Aktivna kategorija</label>
  <div class="radnje siroko">
    <button class="dugme glavno">Sačuvaj</button>
    <a class="dugme" href="/konkursi/${konkursId}">Odustani</a>
  </div>
</form>
</@o.stranica>
